package com.zeeyeh.quyvera.plugin.sdk.event.permission;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Qinloren
 * @date 2026/11/30 15:32
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PermissionDeletePostEvent extends Event {

    /**
     * 权限Id
     */
    private Long permissionId;
}
