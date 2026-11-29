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
    INVALID_REFRESH_TOKEN(32005, "error.auth.token.invalid"),
    ROLE_EXIST(32006, "error.role.exist"),
    ROLE_NOT_EXIST(32007, "error.role.not.exist"),
    ROLE_UPDATE_FAILED(32008, "error.role.update.failed"),
    ROLE_DETAIL_INVALID_TYPE(32009, "error.role.detail.invalid.type"),
    USER_ALREADY_BIND_ROLE(32010, "error.user.already.bind.role"),
    USER_NOT_BIND_ROLE(32011, "error.user.not.bind.role"),
    USER_UNBIND_ROLE_FAILED(32012, "error.user.unbind.role.failed"),
    USER_NOT_BIND_ANY_ROLE(32013, "error.user.not.bind.any.role")
    ;
    private final Integer code;
    private final String key;
}
