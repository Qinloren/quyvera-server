package com.zeeyeh.quyvera.plugin.sdk.event.auth;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import com.zeeyeh.quyvera.plugin.sdk.event.user.enums.UserStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 注册前事件
 * @author Qinloren
 * @date 2026/11/28 11:30
 */
public class AuthRegisterPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 用户名
     */
    @Getter
    @Setter
    private String username;

    /**
     * 密码
     */
    @Getter
    @Setter
    private String password;

    /**
     * 手机号
     */
    @Getter
    @Setter
    private String phone;

    /**
     * 邮箱
     */
    @Getter
    @Setter
    private String email;

    /**
     * 状态：0=正常、1=禁用、2=未激活
     */
    @Getter
    @Setter
    private UserStatus status;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
