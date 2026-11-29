package com.zeeyeh.quyvera.plugin.sdk.event.role;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 查询角色详情后事件
 * @author Qinloren
 * @date 2026/11/29 17:40
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleFindDetailPostEvent extends Event {

    /**
     * 查询类型
     */
    private String type;

    /**
     * 查询值
     */
    private String key;
}
