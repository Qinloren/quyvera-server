package com.zeeyeh.quyvera.auth.dto;

import com.zeeyeh.quyvera.plugin.sdk.event.user.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 注册请求参数
 * @author Qinloren
 * @date 2026/11/28 11:17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDto {

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 状态：0=正常、1=禁用、2=未激活
     */
    private UserStatus status;
}
