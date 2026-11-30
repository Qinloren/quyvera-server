package com.zeeyeh.quyvera.plugin.sdk.event.menu;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Qinloren
 * @date 2026/11/30 19:53
 */
public class MenuFindDetailPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 查询键
     */
    @Getter
    @Setter
    private String key;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
