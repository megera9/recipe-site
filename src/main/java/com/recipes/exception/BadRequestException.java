package com.recipes.exception;

/** Ошибка данных, относящаяся к конкретному полю (field может быть null). */
public class BadRequestException extends RuntimeException {

    private final String field;

    public BadRequestException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
