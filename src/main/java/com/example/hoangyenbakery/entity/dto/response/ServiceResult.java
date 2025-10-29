package com.example.hoangyenbakery.entity.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServiceResult<T> {
    private boolean success;
    private String code;
    private String message;
    private T data;

    public static <T> ServiceResult<T> success(T data, String message) {
        return ServiceResult.<T>builder()
                .success(true)
                .code("SUCCESS")
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ServiceResult<T> fail(String code, String message) {
        return ServiceResult.<T>builder()
                .success(false)
                .code(code)
                .message(message)
                .data(null)
                .build();
    }

    public static ServiceResult deleteSuccess(String message) {
        return ServiceResult.builder()
                .success(true)
                .code("SUCCESS")
                .message(message)
                .build();
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
