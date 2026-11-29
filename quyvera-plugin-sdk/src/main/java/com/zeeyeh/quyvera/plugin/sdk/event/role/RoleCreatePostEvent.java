package com.zeeyeh.quyvera.plugin.sdk.event.role;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色创建后事件
 * @author Qinloren
 * @date 2026/11/29 17:35
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleCreatePostEvent extends Event {

    /**
     * 角色编码
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer order;

    /**
     * 状态：0=启用、1=禁用
     */
    private Boolean status;
}
