package com.example.hoangyenbakery.exception;

import lombok.Getter;

@Getter
public class HoangYenException extends RuntimeException{

    private final ErrorCode errorCode;

    public HoangYenException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
