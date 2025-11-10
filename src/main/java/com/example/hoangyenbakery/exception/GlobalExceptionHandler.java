package com.example.hoangyenbakery.exception;

import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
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
    public ResponseEntity<ServiceResult<Object>> handleForbidden(NoPermissionException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ServiceResult.fail(ErrorCode.NO_PERMISSION.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(NotFound.class)
    public ResponseEntity<ServiceResult<Object>> handleNotFoundException(NotFound ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ServiceResult.fail(ErrorCode.NOT_FOUND.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(ResourceExistException.class)
    public ResponseEntity<ServiceResult<Object>> handleDuplicateException(ResourceExistException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ServiceResult.fail(ErrorCode.EXIST.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(InternalServerError.class)
    public ResponseEntity<ServiceResult<Object>> handleInternalErrorException(InternalServerError ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ServiceResult.fail(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ServiceResult<Object>> handleBadRequestErrorException(BadRequestException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ServiceResult.fail(ErrorCode.BAD_REQUEST.getCode(), ex.getMessage()));
    }
}
