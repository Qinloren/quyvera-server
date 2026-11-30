package com.zeeyeh.quyvera.plugin.sdk.event.role.rel;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.model.domain.RoleRef;
import com.zeeyeh.quyvera.plugin.sdk.model.domain.UserRef;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 解绑用户角色后事件
 * @author Qinloren
 * @date 2026/11/30 18:01
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleUnBindUserPostEvent extends Event {

    /**
     * 用户
     */
    private UserRef user;

    /**
     * 角色
     */
    private RoleRef role;
}
