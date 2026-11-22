package com.zeeyeh.quyvera.auth.service.impl;

import com.alibaba.fastjson2.JSON;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.vo.LoginVo;
import com.zeeyeh.quyvera.auth.service.AuthService;
import com.zeeyeh.quyvera.common.core.exception.BusinessExceptions;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import com.zeeyeh.quyvera.common.plugin.client.PluginApiTemplate;
import com.zeeyeh.quyvera.plugin.sdk.auth.AuthRequest;
import com.zeeyeh.quyvera.plugin.sdk.auth.AuthResult;
import com.zeeyeh.quyvera.plugin.sdk.auth.AuthStrategy;
import com.zeeyeh.quyvera.plugin.sdk.exceptions.PluginServiceException;
import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/10/24 16:01
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final PluginApiTemplate pluginApiTemplate;

    @Override
    public Map<String, Object> login(String type, Map<String, Object> params) {
        AuthRequest authRequest = new AuthRequest(type, params);
        AuthResult authResult = callLoginStrategy(authRequest);
        BusinessAsserts.check(!authResult.isSuccess(), () -> {
            BusinessExceptions businessExceptions = new BusinessExceptions(AuthErrorCode.AUTH_FAILURE.getCode(), authResult.getErrorMessage());
            businessExceptions.setTranslated(false);
            return businessExceptions;
        });
        return authResult.getParams();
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
}
