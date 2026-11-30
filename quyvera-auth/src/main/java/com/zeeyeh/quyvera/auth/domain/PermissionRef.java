package com.zeeyeh.quyvera.auth.domain;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @author Qinloren
 * @date 2026/11/30 16:13
 */
public sealed interface PermissionRef permits PermissionRef.ById, PermissionRef.ByCode {

    Pattern ID_PATTERN = Pattern.compile("\\d{1,19}");

    record ById(Long permissionId) implements PermissionRef {
        public ById {
            Objects.requireNonNull(permissionId, "permissionId 不能为空");
            if (permissionId <= 0) {
                throw new IllegalArgumentException("permissionId 必须为正数: " + permissionId);
            }
        }

        @Override
        public @NotNull String toString() {
            return "ById[%s]".formatted(permissionId);
        }
    }

    record ByCode(String code) implements PermissionRef {
        public ByCode {
            Objects.requireNonNull(code, "code 不能为空");
            if (code.isEmpty()) {
                throw new IllegalArgumentException("code 不能为空");
            }
        }

        @Override
        public @NotNull String toString() {
            return "ByCode[%s]".formatted(code);
        }
    }

    static PermissionRef parse(String raw) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("权限标识不能为空");
        }
        if (!ID_PATTERN.matcher(text).matches()) {
            return new ByCode(text);
        }
        try {
            return new ById(Long.parseLong(text));
        } catch (NumberFormatException e) {
            return new ByCode(text);
        }
    }
}
