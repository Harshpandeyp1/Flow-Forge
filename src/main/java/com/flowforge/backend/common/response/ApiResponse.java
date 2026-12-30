package com.flowforge.backend.common.response;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Map<String, String> errors,
        LocalDateTime timestamp
){
    public static <T> ApiResponse<T> success(String message,T data){
        return new ApiResponse<>(
                true,
                message,
                data,
                null,
                LocalDateTime.now()
        );

    }
    public static <T> ApiResponse<T> failure(String message) {
        return new ApiResponse<>(
                false,
                message,
                null,
                null,
                LocalDateTime.now()
        );
    }
    public static <T> ApiResponse<T> validationFailure(
            String message,
            Map<String, String> errors
    ) {
        return new ApiResponse<>(
                false,
                message,
                null,
                errors,
                LocalDateTime.now()
        );
    }
}


