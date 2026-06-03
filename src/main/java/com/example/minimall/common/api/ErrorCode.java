package com.example.minimall.common.api;


public enum ErrorCode {
    SUCCESS("0"),
    BAD_REQUEST("400"),
    UNAUTHORIZED("401"),
    NOT_FOUND("404"),
    STOCK_NOT_ENOUGH("ORDER_001"),
    LOCK_BUSY("ORDER_002"),
    SYSTEM_ERROR("500");

    private final String code;

    ErrorCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
