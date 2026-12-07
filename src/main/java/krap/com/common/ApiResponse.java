package krap.com.common;

import krap.com.common.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiResponse<T> {

    private final String code;
    private final String message;
    private final T data;
    private final String traceId;

    public static <T> ApiResponse<T> success(T data, String traceId) {
        return new ApiResponse<>("SUCCESS", "响应成功", data, traceId);
    }

    public static ApiResponse<Void> success(String traceId) {
        return ApiResponse.<Void>success(null, traceId);
    }

    public static ApiResponse<Void> failure(String code, String message, String traceId) {
        return new ApiResponse<>(code, message, null, traceId);
    }

    public static ApiResponse<Void> failure(BusinessException ex, String traceId) {
        return new ApiResponse<>(ex.getCode(), ex.getMessage(), null, traceId);
    }
}