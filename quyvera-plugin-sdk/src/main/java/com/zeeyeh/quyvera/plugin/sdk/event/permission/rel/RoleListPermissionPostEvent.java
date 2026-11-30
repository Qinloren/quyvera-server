package com.zeeyeh.quyvera.plugin.sdk.event.permission.rel;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 获取角色关联所有权限后事件
 * @author Qinloren
 * @date 2026/11/30 17:14
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleListPermissionPostEvent extends Event {

    /**
     * 角色Id
     */
    private Long roleId;
}

