package com.zeeyeh.quyvera.auth.vo;

import com.zeeyeh.quyvera.plugin.sdk.auth.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录结果
 * @author Qinloren
 * @date 2026/11/27 22:17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVo {

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 用户信息
     */
    private UserInfo detail;
}
