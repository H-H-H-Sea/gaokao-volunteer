package com.gaokao.importer;

import lombok.Getter;

/**
 * 导入行校验异常，携带错误码与信息，用于记录 data_import_error。
 */
@Getter
public class RowValidationException extends RuntimeException {

    private final String code;

    public RowValidationException(String code, String message) {
        super(message);
        this.code = code;
    }
}
