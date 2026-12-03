package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.LinkedHashMap;
import java.util.Map;

@Schema(description = "Описание ошибки, которую возвращает API")
public class ApiError {

    @Schema(description = "Время ошибки", example = "2026-10-28T16:30:00")
    private String timestamp;

    @Schema(description = "HTTP-код", example = "400")
    private int status;

    @Schema(description = "Краткое название ошибки", example = "Bad Request")
    private String error;

    @Schema(description = "Понятное описание ошибки", example = "Проверьте правильность заполнения полей")
    private String message;

    @Schema(description = "Адрес запроса", example = "/api/recipes")
    private String path;

    @Schema(description = "Ошибки по полям: имя поля -> текст ошибки")
    private Map<String, String> fieldErrors = new LinkedHashMap<>();

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public Map<String, String> getFieldErrors() { return fieldErrors; }
    public void setFieldErrors(Map<String, String> fieldErrors) { this.fieldErrors = fieldErrors; }
}
