package com.zeeyeh.quyvera.common.core.exception;

import cn.hutool.core.text.StrFormatter;
import com.zeeyeh.quyvera.common.core.constant.ErrorCode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.util.Map;

/**
 * 业务异常
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BusinessExceptions extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    @Getter
    @Setter
    private boolean translated = true;

    private Integer code;

    private String detailMessage;

    public BusinessExceptions(ErrorCode errorCode) {
        super(errorCode.getKey());
        this.code = errorCode.getCode();
    }

    public BusinessExceptions(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessExceptions(Integer code, String message, Object... args) {
        super(StrFormatter.format(message, args));
        this.code = code;
    }

    public BusinessExceptions(Integer code, String message, Map<String, Object> args) {
        super(StrFormatter.format(message, args, true));
        this.code = code;
    }
}

