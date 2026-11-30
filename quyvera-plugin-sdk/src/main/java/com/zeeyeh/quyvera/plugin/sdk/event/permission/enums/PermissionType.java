package com.zeeyeh.quyvera.plugin.sdk.event.permission.enums;

import com.zeeyeh.quyvera.common.core.enums.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Qinloren
 * @date 2026/11/30 15:38
 */
@Getter
@AllArgsConstructor
public enum PermissionType implements BaseEnum<Integer> {
    MENU(0, "MENU"),
    BUTTON(1, "BUTTON"),
    API(2, "API"),
    ;
    private final Integer value;
    private final String description;

    public static PermissionType fromValue(Integer value) {
        return BaseEnum.fromValue(PermissionType.class, value);
    }
}

