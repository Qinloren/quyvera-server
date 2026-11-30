package com.zeeyeh.quyvera.plugin.sdk.event.menu;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Qinloren
 * @date 2026/11/30 19:53
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MenuFindDetailPostEvent extends Event {

    /**
     * 查询键
     */
    private String key;
}
