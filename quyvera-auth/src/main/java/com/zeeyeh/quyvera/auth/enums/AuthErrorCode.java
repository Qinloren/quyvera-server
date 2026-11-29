package com.zeeyeh.quyvera.auth.enums;

import com.zeeyeh.quyvera.common.core.constant.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 认证错误定义
 * @author Qinloren
 * @date 2026/10/24 16:29
 */
@Getter
@AllArgsConstructor
public enum AuthErrorCode implements ErrorCode {
    AUTH_NOT_SUPPORTED_STRATEGY_ERROR(32001, "error.auth.not.supported.strategy"),
    AUTH_FAILURE(32002, "error.auth.failure"),
    AUTH_LOGIN_TYPE_NOT_NULL(32003, "error.auth.not.null"),
    LOGOUT_FAILURE(32004, "error.auth.logout.failure"),
    INVALID_REFRESH_TOKEN(32005, "error.auth.token.invalid");
    private final Integer code;
    private final String key;
}
