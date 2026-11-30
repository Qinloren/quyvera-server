package com.zeeyeh.quyvera.plugin.sdk.event.menu;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Qinloren
 * @date 2026/11/30 19:51
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MenuDeletePostEvent extends Event {

    /**
     * 菜单Id
     */
    private Long menuId;
}
