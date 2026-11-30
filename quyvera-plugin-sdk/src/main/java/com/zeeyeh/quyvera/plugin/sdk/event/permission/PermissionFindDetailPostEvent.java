package com.zeeyeh.quyvera.plugin.sdk.event.permission;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限查询详情后事件
 * @author Qinloren
 * @date 2026/11/30 15:32
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PermissionFindDetailPostEvent extends Event {

    /**
     * 查询 key
     */
    private String key;
}
