package com.zeeyeh.quyvera.auth.domain;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @author Qinloren
 * @date 2026/11/29 20:01
 */
public sealed interface UserRef permits UserRef.ByUserId, UserRef.ByUsername {

    Pattern ID_PATTERN = Pattern.compile("\\d{1,19}");

    record ByUserId (Long userId) implements UserRef {
        public ByUserId {
            Objects.requireNonNull(userId, "userId 不能为空");
            if (userId <= 0) {
                throw new IllegalArgumentException("userId 必须为正数: " + userId);
            }
        }

        @Override
        public @NotNull String toString() {
            return "ByUserId[%s]".formatted(userId);
        }
    }

    record ByUsername (String username) implements UserRef {
        public ByUsername {
            Objects.requireNonNull(username, "username 不能为空");
            if (username.isEmpty()) {
                throw new IllegalArgumentException("username 不能为空");
            }
        }

        @Override
        public @NotNull String toString() {
            return "ByUsername[%s]".formatted(username);
        }
    }

    static UserRef ofUserId(Long userId) {
        return new ByUserId(userId);
    }

    static UserRef ofUsername(String username) {
        return new ByUsername(username);
    }

    static UserRef parse(String raw) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("用户标识不能为空");
        }
        if (!ID_PATTERN.matcher(text).matches()) {
            return new ByUsername(text);
        }
        try {
            return new ByUserId(Long.parseLong(text));
        } catch (NumberFormatException e) {
            return new ByUsername(text);
        }
    }
}
