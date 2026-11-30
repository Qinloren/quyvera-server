package com.zeeyeh.quyvera.auth.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.zeeyeh.quyvera.common.core.enums.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 权限类型
 * @author Qinloren
 * @date 2026/11/30 13:20
 */
@Getter
@AllArgsConstructor
public enum PermissionType implements BaseEnum<Integer> {
    MENU(0, "MENU"),
    BUTTON(1, "BUTTON"),
    API(2, "API"),
    ;
    @EnumValue
    private final Integer value;
    private final String description;

    public static PermissionType fromValue(Integer value) {
        return BaseEnum.fromValue(PermissionType.class, value);
    }
}
