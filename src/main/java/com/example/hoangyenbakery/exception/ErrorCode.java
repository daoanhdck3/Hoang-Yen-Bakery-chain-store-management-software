package com.example.hoangyenbakery.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    TEST_EX("001","test error ex"),
    NO_PERMISSION("002","no permission"),
    NOT_FOUND("003","not found"),
    EXIST("004", "EXIST"),
    REQUEST_NULL("005","request null"),
    INTERNAL_SERVER_ERROR("006","Internal Server Error"),
    BAD_REQUEST("007", "Bad Request");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
