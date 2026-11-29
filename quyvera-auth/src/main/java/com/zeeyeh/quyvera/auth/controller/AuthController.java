package com.zeeyeh.quyvera.auth.controller;

import cn.hutool.core.util.StrUtil;
import com.zeeyeh.quyvera.auth.dto.RegisterDto;
import com.zeeyeh.quyvera.auth.dto.UserLoginLogPageQueryDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.service.AuthService;
import com.zeeyeh.quyvera.auth.service.UserLoginLogService;
import com.zeeyeh.quyvera.auth.vo.LoginVo;
import com.zeeyeh.quyvera.auth.vo.RefreshVo;
import com.zeeyeh.quyvera.auth.vo.UserLoginLogVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import com.zeeyeh.quyvera.common.entity.CurrentUserPrincipal;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginEvent;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginParam;
import com.zeeyeh.quyvera.plugin.sdk.event.auth.*;
import com.zeeyeh.quyvera.plugin.sdk.event.user.UserLoginLogSearchPostEvent;
import com.zeeyeh.quyvera.plugin.sdk.event.user.UserLoginLogSearchPreEvent;
import com.zeeyeh.quyvera.plugin.sdk.event.user.entity.UserVo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/11/17 10:59
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserLoginLogService userLoginLogService;

    /**
     * 登录
     * @param type 登录类型
     * @param params 登录参数
     * @return 登录结果
     */
    @PostMapping("/login")
    @ResponseBody
    @PluginEvent(value = AuthLoginPreEvent.class, params = {
            @PluginParam(name = "type", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "params", mode = PluginParam.Mode.PROPERTY)
    })
    @PluginEvent(value = AuthLoginPostEvent.class, phase = PluginEvent.Phase.POST)
    public LoginVo login(@RequestParam("type") String type, @RequestParam Map<String, Object> params, HttpServletRequest request) {
        return authService.login(type, params, request);
    }

    /**
     * 注册
     * @param dto 注册参数
     * @return 用户信息
     */
    @PostMapping("/register")
    @ResponseBody
    @PluginEvent(value = AuthRegisterPreEvent.class, params = {
            @PluginParam(name = "dto", mode = PluginParam.Mode.BEAN),
            @PluginParam(name = "request", mode = PluginParam.Mode.BEAN, ignore = true)
    })
    @PluginEvent(value = AuthRegisterPostEvent.class, phase = PluginEvent.Phase.POST)
    public UserVo register(@RequestParam RegisterDto dto, HttpServletRequest request) {
        return authService.register(dto, request);
    }

    /**
     * 退出登录
     * @param principal 当前用户信息
     */
    @PostMapping("/logout")
    @PluginEvent(AuthLogoutPreEvent.class)
    @PluginEvent(value = AuthLogoutPostEvent.class, phase = PluginEvent.Phase.POST)
    public void logout(@AuthenticationPrincipal CurrentUserPrincipal principal) {
        authService.logout(
                principal.getUserId(),
                principal.getSessionId(),
                principal.getAccessId());
    }

    /**
     * 刷新Token
     * @param token refreshToken
     * @return 刷新结果
     */
    @PostMapping("/refresh")
    @ResponseBody
    @PluginEvent(AuthRefreshTokenPreEvent.class)
    @PluginEvent(value = AuthRefreshTokenPostEvent.class, phase = PluginEvent.Phase.POST)
    public RefreshVo refresh(@RequestHeader(HttpHeaders.AUTHORIZATION) String token) {
        boolean isValid = StrUtil.isNotBlank(token) && StrUtil.isSubEquals(token, 0, "Bearer ", 0, 7, true);
        BusinessAsserts.check(!isValid, AuthErrorCode.INVALID_REFRESH_TOKEN);
        token = StrUtil.subBefore(token, "Bearer ", false);
        return authService.refresh(token);
    }

    /**
     * 用户记录分页查询
     * @param dto 用户记录分页查询参数
     * @return 用户记录分页结果
     */
    @GetMapping("/search")
    @ResponseBody
    @PluginEvent(UserLoginLogSearchPreEvent.class)
    @PluginEvent(value = UserLoginLogSearchPostEvent.class, phase = PluginEvent.Phase.POST)
    public PageResult<UserLoginLogVo> pageQuery(UserLoginLogPageQueryDto dto) {
        return userLoginLogService.pageQuery(dto);
    }
}
