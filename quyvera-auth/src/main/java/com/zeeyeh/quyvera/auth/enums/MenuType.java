package com.zeeyeh.quyvera.auth.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.zeeyeh.quyvera.common.core.enums.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Qinloren
 * @date 2026/11/30 18:38
 */
@Getter
@AllArgsConstructor
public enum MenuType implements BaseEnum<Integer> {
    DIRECTORY(0, "目录"),
    MENU(1, "菜单");

    @EnumValue
    private final Integer value;
    private final String description;

    public static MenuType fromValue(Integer value) {
        return BaseEnum.fromValue(MenuType.class, value);
    }
}
