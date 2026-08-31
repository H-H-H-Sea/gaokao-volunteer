package com.gaokao.exception;

import com.gaokao.common.Result;
import lombok.Getter;

/**
 * 业务异常，携带错误码。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(Result.CODE_ERROR, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
