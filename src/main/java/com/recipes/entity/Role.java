package com.recipes.entity;


public enum Role {
    USER("Пользователь"),
    AUTHOR("Автор рецептов"),
    ADMIN("Администратор");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
