package com.zeeyeh.quyvera.auth.domain;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @author Qinloren
 * @date 2026/11/29 20:07
 */
public sealed interface RoleRef permits RoleRef.ByRoleId, RoleRef.ByRoleCode {

    Pattern ID_PATTERN = Pattern.compile("\\d{1,19}");

    record ByRoleId(Long roleId) implements RoleRef {
        public ByRoleId {
            Objects.requireNonNull(roleId, "roleId 不能为空");
            if (roleId <= 0) {
                throw new IllegalArgumentException("roleId 必须为正数: " + roleId);
            }
        }

        @Override
        public @NotNull String toString() {
            return "ByRoleId[%s]".formatted(roleId);
        }
    }

    record ByRoleCode(String code) implements RoleRef {
        public ByRoleCode {
            Objects.requireNonNull(code, "code 不能为空");
            code = code.trim();
            if (code.isEmpty()) {
                throw new IllegalArgumentException("code 不能为空");
            }
        }

        @Override
        public @NotNull String toString() {
            return "ByRoleCode[%s]".formatted(code);
        }
    }

    static RoleRef ofRoleId(Long roleId) {
        return new ByRoleId(roleId);
    }

    static RoleRef ofRoleCode(String code) {
        return new ByRoleCode(code);
    }

    static RoleRef parse(String raw) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("角色标识不能为空");
        }
        if (!ID_PATTERN.matcher(text).matches()) {
            return new ByRoleCode(text);
        }
        try {
            return new ByRoleId(Long.parseLong(text));
        } catch (NumberFormatException e) {
            return new ByRoleCode(text);
        }
    }
}
