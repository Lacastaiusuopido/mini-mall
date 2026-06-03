package com.example.minimall.common.exception;

import com.example.minimall.common.api.ErrorCode;

/**
 * 业务异常。负责抛像库存不足、商品不存在这类可预期问题
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
