package com.zeeyeh.quyvera.gateway.filter;

import com.zeeyeh.quyvera.gateway.config.properties.GatewaySecurityProperties;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NullMarked;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.PathContainer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.pattern.PathPatternParser;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

/**
 * @author Qinloren
 * @date 2026/10/20 19:50
 */
@NullMarked
@Component
@RequiredArgsConstructor
public class AuthorizationGlobalFilter implements GlobalFilter, Ordered {

    private final GatewaySecurityProperties properties;
    private final ReactiveRedisTemplate<String, Object> redisTemplate;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        ServerWebExchange sanitizedExchange = removeIdentityHeaders(exchange);
        if (isWhitelisted(path)) {
            return chain.filter(sanitizedExchange);
        }
        return exchange.getPrincipal()
                .ofType(JwtAuthenticationToken.class)
                .map(JwtAuthenticationToken::getToken)
                .map(Optional::of)
                .defaultIfEmpty(Optional.empty())
                .flatMap(optional -> {
                    if (optional.isEmpty()) {
                        return unauthorized(exchange);
                    }
                    Jwt jwt = optional.get();
                    return validateSession(jwt)
                            .flatMap(valid -> {
                                if (!valid) {
                                    return unauthorized(exchange);
                                }
                                return forwardRequest(sanitizedExchange, chain, jwt);
                            });
                })
                .onErrorResume(DataAccessException.class, exception -> serviceUnavailable(exchange));
    }

    private boolean isWhitelisted(String path) {
        PathContainer pathContainer = PathContainer.parsePath(path);
        return properties.getWhitelist().stream()
                .anyMatch(pattern -> PathPatternParser.defaultInstance
                        .parse(pattern)
                        .matches(pathContainer));
    }

    private ServerWebExchange removeIdentityHeaders(ServerWebExchange exchange) {
        ServerHttpRequest request = exchange.getRequest()
                .mutate()
                .headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-Session-Id");
                    headers.remove("X-Access-Id");
                    headers.remove("X-User-Name");
                    headers.remove("X-User-Roles");
                }).build();
        return exchange.mutate().request(request).build();
    }

    private Mono<Boolean> validateSession(Jwt jwt) {
        String userId = jwt.getSubject();
        String sessionId = jwt.getClaimAsString("sid");
        String accessId = jwt.getId();
        if (StringUtils.isAnyBlank(userId, sessionId, accessId)) {
            return Mono.just(false);
        }
        String redisKey = "quyvera:auth:{%s}:session:%s".formatted(userId, sessionId);
        return redisTemplate.opsForHash()
                .get(redisKey, "accessId")
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(accessId::equals)
                .defaultIfEmpty(false);
    }

    private Mono<Void> forwardRequest(ServerWebExchange exchange, GatewayFilterChain chain, Jwt jwt) {
        String userId = jwt.getSubject();
        String sessionId = jwt.getClaimAsString("sid");
        String accessId = jwt.getId();
        ServerHttpRequest mutatedRequest = exchange.getRequest()
                .mutate()
                .headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-Session-Id");
                    headers.remove("X-Access-Id");
                    headers.remove("X-User-Name");
                    headers.remove("X-User-Roles");
                    headers.set("X-User-Id", userId);
                    headers.set("X-Session-Id", sessionId);
                    headers.set("X-Access-Id", accessId);
                }).build();
        return chain.filter(exchange.mutate()
                .request(mutatedRequest).build());
    }

    /**
     * 无权限
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    /**
     * 系统错误
     */
    private Mono<Void> serviceUnavailable(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -50;
    }
}
