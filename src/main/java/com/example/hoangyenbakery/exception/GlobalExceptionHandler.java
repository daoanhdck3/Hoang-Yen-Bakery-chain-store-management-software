package com.example.hoangyenbakery.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(HoangYenException.class)
    protected ResponseEntity<ErrorResponse> handleFinanceException(HoangYenException ex) {
        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .code(ex.getErrorCode().getCode())
                        .message(ex.getErrorCode().getMessage())
                        .build());
    }

//    @ExceptionHandler(Exception.class)
//    protected ResponseEntity<ErrorResponse> handleTestException(Exception ex) {
//        return ResponseEntity
//                .status(HttpStatus.INTERNAL_SERVER_ERROR)
//                .body(ErrorResponse.builder()
//                        .code(ErrorCode.TEST_EX.getCode())
//                        .message(ErrorCode.TEST_EX.getMessage())
//                        .build());
//    }

    @ExceptionHandler(NoPermissionException.class)
    protected ResponseEntity<ErrorResponse> handleNoPermissionException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.builder()
                        .code(ErrorCode.NO_PERMISSION.getCode())
                        .message(ex.getMessage())
                        .build());
    }

    @ExceptionHandler(NotFound.class)
    protected ResponseEntity<ErrorResponse> handleNotFoundException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.builder()
                        .code(ErrorCode.NOT_FOUND.getCode())
                        .message(ex.getMessage())
                        .build());
    }
    @ExceptionHandler(ResourceExistException.class)
    protected ResponseEntity<ErrorResponse> handleResourceExistException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.builder()
                        .code(ErrorCode.EXIST.getCode())
                        .message(ex.getMessage())
                        .build());
    }
}
