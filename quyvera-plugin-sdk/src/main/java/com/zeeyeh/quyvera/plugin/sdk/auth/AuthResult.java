package com.zeeyeh.quyvera.plugin.sdk.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 认证结果
 * @author Qinloren
 * @date 2026/10/24 15:37
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResult {

    /**
     * 是否认证成功
     */
    private boolean success;

    /**
     * 认证错误内容
     */
    private String errorMessage;

    /**
     * 认证结果数据
     */
    private Map<String, Object> params = new LinkedHashMap<>();


}
