package com.zeeyeh.quyvera.plugin.sdk.event.auth;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import com.zeeyeh.quyvera.plugin.sdk.event.user.enums.UserStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 注册后事件
 * @author Qinloren
 * @date 2026/11/28 11:31
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AuthRegisterPostEvent extends Event {
    private boolean vetoed;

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
