package com.zeeyeh.quyvera.plugin.sdk.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 认证数据
 * @author Qinloren
 * @date 2026/11/27 22:12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthData {

    /**
     * 用户信息
     */
    private UserInfo userInfo;
}
