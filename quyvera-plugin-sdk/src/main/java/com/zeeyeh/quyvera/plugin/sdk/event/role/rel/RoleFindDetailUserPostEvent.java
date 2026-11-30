package com.zeeyeh.quyvera.plugin.sdk.event.role.rel;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 获取用户角色信息后事件
 * @author Qinloren
 * @date 2026/11/30 18:02
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleFindDetailUserPostEvent extends Event {

    /**
     * 用户Id
     */
    private Long userId;
}
