package com.zeeyeh.quyvera.auth.service.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.alibaba.fastjson2.JSON;
import com.zeeyeh.quyvera.auth.config.properties.AppTokenProperties;
import com.zeeyeh.quyvera.auth.dto.RegisterDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.service.AuthService;
import com.zeeyeh.quyvera.auth.task.event.AuthCompletionEvent;
import com.zeeyeh.quyvera.auth.vo.LoginVo;
import com.zeeyeh.quyvera.auth.vo.RefreshVo;
import com.zeeyeh.quyvera.common.core.exception.BusinessExceptions;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import com.zeeyeh.quyvera.common.core.utils.TokenUtil;
import com.zeeyeh.quyvera.common.plugin.client.PluginApiTemplate;
import com.zeeyeh.quyvera.plugin.sdk.auth.*;
import com.zeeyeh.quyvera.plugin.sdk.event.user.entity.UserVo;
import com.zeeyeh.quyvera.plugin.sdk.event.user.enums.UserStatus;
import com.zeeyeh.quyvera.plugin.sdk.exceptions.PluginServiceException;
import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionResult;
import com.zeeyeh.quyvera.user.api.v1.CreateUserRequest;
import com.zeeyeh.quyvera.user.api.v1.UserServiceGrpc;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.util.*;

/**
 * @author Qinloren
 * @date 2026/10/24 16:01
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final PluginApiTemplate pluginApiTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final AppTokenProperties appTokenProperties;
    private final DefaultRedisScript<Long> cacheUserLoginSessionScript;
    private final DefaultRedisScript<Long> logoutUserLoginSessionScript;
    private final UserServiceGrpc.UserServiceBlockingStub userServiceStub;
    private final DefaultRedisScript<Long> rotateRefreshTokenScript;

    @SuppressWarnings("unchecked")
    @Override
    public LoginVo login(String type, Map<String, Object> params, HttpServletRequest request) {
        AuthRequest authRequest = new AuthRequest(type, params);
        AuthResult authResult = callLoginStrategy(authRequest);
        BusinessAsserts.check(!authResult.isSuccess(), () -> {
            BusinessExceptions businessExceptions = new BusinessExceptions(AuthErrorCode.AUTH_FAILURE.getCode(), authResult.getErrorMessage());
            businessExceptions.setTranslated(false);
            return businessExceptions;
        });
        AuthData data = authResult.getData();
        UserInfo userInfo = data.getUserInfo();
        applicationEventPublisher.publishEvent(new AuthCompletionEvent(type, authResult, request));
        BusinessAsserts.check(
                !StringUtils.isBlank("accessToken") && !StringUtils.isBlank("refreshToken"),
                AuthErrorCode.AUTH_FAILURE
        );
        String secretKey = appTokenProperties.getSecret();
        int accessExpire = appTokenProperties.getAccessExpire();
        int refreshExpire = appTokenProperties.getRefreshExpire();
        boolean rememberMe = Boolean.parseBoolean(String.valueOf(params.getOrDefault("rememberMe", false)));
        JwtBuilder accessTokenBuilder = TokenUtil.builder(secretKey, accessExpire).generateToken(String.valueOf(userInfo.getId()));
        String sessionId = IdUtil.fastSimpleUUID();
        accessTokenBuilder.claim("sid", sessionId);
        String accessToken = accessTokenBuilder.compact();
        String refreshToken = null;
        if (rememberMe) {
            JwtBuilder refreshTokenBuilder = TokenUtil.builder(secretKey, refreshExpire).generateToken(String.valueOf(userInfo.getId()));
            refreshTokenBuilder.claim("sid", sessionId);
            refreshToken = refreshTokenBuilder.compact();
        }
        Map<String, Object> detail = (Map<String, Object>) params.get("detail");
        Long userId = Long.valueOf(String.valueOf(detail.getOrDefault("id", null)));
        cacheToken(userId, rememberMe, sessionId, accessToken, refreshToken, request);
        return new LoginVo(accessToken, refreshToken, userInfo);
    }

    private void cacheToken(Long userId, boolean rememberMe, String sessionId, String accessToken, String refreshToken, HttpServletRequest request) {
        JwtParser jwtParser = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(
                        appTokenProperties.getSecret().getBytes(StandardCharsets.UTF_8)))
                .build();
        String accessId = jwtParser.parseSignedClaims(accessToken)
                .getPayload().getId();
        String accessTokenRedisKey = "quyvera:auth:{%s}:session:%s".formatted(userId, sessionId);
        String accessTokenListRedisKey = "quyvera:auth:{%s}:sessions".formatted(userId);
        Map<String, String> values = new HashMap<>();
        values.put("accessId", accessId);
        if (rememberMe && StringUtils.isNotBlank(refreshToken)) {
            String refreshId = jwtParser.parseSignedClaims(refreshToken)
                    .getPayload().getId();
            values.put("refreshId", refreshId);
        }
        values.put("rememberMe", String.valueOf(rememberMe));
        String ip = JakartaServletUtil.getClientIP(request);
        values.put("ip", ip);
        String deviceName = JakartaServletUtil.getHeader(request, "X-Device-Name", StandardCharsets.UTF_8);
        values.put("deviceName", deviceName);
        String deviceId = JakartaServletUtil.getHeader(request, "X-Device-Id", StandardCharsets.UTF_8);
        values.put("deviceId", deviceId);
        String deviceType = JakartaServletUtil.getHeader(request, "X-Device-Type", StandardCharsets.UTF_8);
        values.put("deviceType", deviceType);
        fillByUserAgent(values, request);
        List<String> args = new ArrayList<>();
        args.add(sessionId);
        int expire = rememberMe ? appTokenProperties.getRefreshExpire() : appTokenProperties.getAccessExpire();
        args.add(String.valueOf(expire));
        values.forEach((key, value) -> {
            args.add(key);
            args.add(value);
        });
        Long result = redisTemplate.execute(
                cacheUserLoginSessionScript,
                List.of(accessTokenRedisKey, accessTokenListRedisKey),
                args.toArray()
        );
        BusinessAsserts.check(!Objects.equals(result, 1L), AuthErrorCode.AUTH_FAILURE);
    }

    private void fillByUserAgent(Map<String, String> values, HttpServletRequest request) {
        String userAgentString = JakartaServletUtil.getHeader(request, HttpHeaders.USER_AGENT, StandardCharsets.UTF_8);
        if (StringUtils.isBlank(userAgentString)) {
            return;
        }
        UserAgent userAgent = UserAgentUtil.parse(userAgentString);
        if (userAgent == null) {
            return;
        }
        if (userAgent.getBrowser() != null) {
            String browserName = userAgent.getBrowser().getName();
            values.put("browser", browserName);
        }
        if (userAgent.getOs() != null) {
            String osName = userAgent.getOs().getName();
            values.put("os", osName);
        }
        if (userAgent.getPlatform() != null) {
            String platformName = userAgent.getPlatform().getName();
            values.put("platform", platformName);
        }
    }

    private AuthResult callLoginStrategy(AuthRequest authRequest) {
        PluginExtensionResult response = pluginApiTemplate.invoke(
                "extension.execute",
                Map.of(
                        "extensionId", AuthStrategy.EXTENSION_ID,
                        "name", authRequest.getType(),
                        "params", authRequest
                ),
                PluginExtensionResult.class
        );
        if (response == null) {
            throw new PluginServiceException("认证策略服务未返回结果");
        }
        if (!AuthStrategy.EXTENSION_ID.equals(response.getExtensionId()) || !authRequest.getType().equals(response.getName())) {
            throw new PluginServiceException("认证策略服务返回结果不匹配");
        }
        if (response.getResultJson() == null) {
            throw new PluginServiceException("认证策略服务返回空数据");
        }
        return JSON.parseObject(response.getResultJson(), AuthResult.class);
    }

    @Override
    public UserVo register(RegisterDto dto, HttpServletRequest request) {
        com.zeeyeh.quyvera.user.api.v1.UserInfo userInfo = userServiceStub.createUser(CreateUserRequest.newBuilder()
                        .setUsername(dto.getUsername())
                        .setPassword(dto.getPassword())
                        .setPhone(dto.getPhone())
                        .setEmail(dto.getEmail())
                        .setStatus(com.zeeyeh.quyvera.user.api.v1.UserStatus.valueOf(dto.getStatus().name()))
                .build());
        return new UserVo(
                userInfo.getUserId(),
                userInfo.getUsername(),
                userInfo.getPhone(),
                userInfo.getEmail(),
                UserStatus.valueOf(userInfo.getStatus().name()),
                userInfo.getRegisterIp(),
                Instant.ofEpochMilli(userInfo.getLastLoginTime()).atZone(ZoneId.systemDefault()).toLocalDateTime(),
                userInfo.getLastLoginIp(),
                Instant.ofEpochMilli(userInfo.getCreateTime()).atZone(ZoneId.systemDefault()).toLocalDateTime(),
                Instant.ofEpochMilli(userInfo.getUpdateTime()).atZone(ZoneId.systemDefault()).toLocalDateTime()
        );
    }

    @Override
    public void logout(Long userId, String sessionId, String accessId) {
        String accessTokenRedisKey = "quyvera:auth:{%s}:session:%s".formatted(userId, sessionId);
        String accessTokenListRedisKey = "quyvera:auth:{%s}:sessions".formatted(userId);
        Long result = redisTemplate.execute(
                logoutUserLoginSessionScript,
                List.of(accessTokenRedisKey, accessTokenListRedisKey),
                sessionId,
                accessId
        );
        BusinessAsserts.check(!Objects.equals(result, 1L), AuthErrorCode.LOGOUT_FAILURE);
    }

    @Override
    public RefreshVo refresh(String refreshToken) {
        SecretKey secretKey = Keys.hmacShaKeyFor(appTokenProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(refreshToken)
                .getPayload();
        String id = claims.getId();
        String userId = claims.getSubject();
        String sessionId = claims.get("sid", String.class);
        BusinessAsserts.check(!StringUtils.isNotBlank(id) ||
                !StringUtils.isNotBlank(userId) ||
                !StringUtils.isNotBlank(sessionId), AuthErrorCode.INVALID_REFRESH_TOKEN);
        String redisKey = "quyvera:auth:{%s}:session:%s".formatted(userId, sessionId);
        Map<Object, Object> session = redisTemplate.opsForHash().entries(redisKey);
        BusinessAsserts.check(session.isEmpty(), AuthErrorCode.INVALID_REFRESH_TOKEN);
        boolean rememberMe = BooleanUtil.toBoolean(String.valueOf(session.get("rememberMe")));
        BusinessAsserts.check(!rememberMe, AuthErrorCode.INVALID_REFRESH_TOKEN);
        Object accessIdValue = session.get("accessId");
        Object redisRefreshIdValue = session.get("refreshId");
        BusinessAsserts.check(accessIdValue == null || redisRefreshIdValue == null, AuthErrorCode.INVALID_REFRESH_TOKEN);
        String accessId = String.valueOf(accessIdValue);
        String currentRefreshId = String.valueOf(redisRefreshIdValue);
        BusinessAsserts.check(!Strings.CS.equals(id, currentRefreshId), AuthErrorCode.INVALID_REFRESH_TOKEN);
        String newAccessId = IdUtil.fastSimpleUUID();
        String accessToken = TokenUtil.builder(appTokenProperties.getSecret(), appTokenProperties.getAccessExpire())
                .generateToken(userId)
                .claim("sid", sessionId)
                .id(newAccessId)
                .compact();
        Long result = redisTemplate.execute(
                rotateRefreshTokenScript,
                Collections.singletonList(redisKey),
                accessId,
                id,
                newAccessId
        );
        BusinessAsserts.check(result != 1L, AuthErrorCode.INVALID_REFRESH_TOKEN);
        return new RefreshVo(accessToken);
    }
}
