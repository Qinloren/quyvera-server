package com.zeeyeh.quyvera.plugin.sdk.auth;

import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtension;

import java.lang.reflect.Type;

/**
 * 登录策略接口
 * @author Qinloren
 * @date 2026/10/24 15:37
 */
public interface AuthStrategy extends PluginExtension<AuthRequest, AuthResult> {

    String EXTENSION_ID = "auth.strategy";

    /**
     * 认证策略名称。
     */
    String type();

    /**
     * 执行认证。
     */
    AuthResult authenticate(AuthRequest request);

    @Override
    default String extensionId() {
        return EXTENSION_ID;
    }

    @Override
    default Type requestType() {
        return AuthRequest.class;
    }

    @Override
    default Type responseType() {
        return AuthResult.class;
    }

    @Override
    default AuthResult execute(AuthRequest request) {
        return authenticate(request);
    }
}