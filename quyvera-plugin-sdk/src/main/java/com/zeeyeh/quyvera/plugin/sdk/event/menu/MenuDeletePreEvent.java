package com.zeeyeh.quyvera.plugin.sdk.event.menu;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Qinloren
 * @date 2026/11/30 19:51
 */
public class MenuDeletePreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 菜单Id
     */
    @Getter
    @Setter
    private Long menuId;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
