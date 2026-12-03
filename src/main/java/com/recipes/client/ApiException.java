package com.recipes.client;

import com.recipes.dto.ApiError;

/** Ошибка, которую вернул REST API (код и тело ApiError). */
public class ApiException extends RuntimeException {

    private final int status;
    private final ApiError error;

    public ApiException(int status, ApiError error) {
        super(error.getMessage());
        this.status = status;
        this.error = error;
    }

    public int getStatus() {
        return status;
    }

    public ApiError getError() {
        return error;
    }
}
