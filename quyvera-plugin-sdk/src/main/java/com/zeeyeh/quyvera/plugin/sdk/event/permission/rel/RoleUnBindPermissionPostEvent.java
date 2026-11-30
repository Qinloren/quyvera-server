package com.zeeyeh.quyvera.plugin.sdk.event.permission.rel;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.PermissionRef;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.RoleRef;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 解绑角色权限后事件
 * @author Qinloren
 * @date 2026/11/30 17:13
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleUnBindPermissionPostEvent extends Event {

    /**
     * 角色
     */
    private RoleRef role;

    /**
     * 权限
     */
    private PermissionRef permission;
}
