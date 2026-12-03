package com.recipes.web;

public class RefSection {

    private final String path;        // categories
    private final String title;       // Категории
    private final String itemName;    // категорию (винительный падеж: "Добавить категорию")
    private final String description; // подзаголовок страницы
    private final String apiPath;     // /api/categories

    public RefSection(String path, String title, String itemName, String description) {
        this.path = path;
        this.title = title;
        this.itemName = itemName;
        this.description = description;
        this.apiPath = "/api/" + path;
    }

    public String getPath() { return path; }
    public String getTitle() { return title; }
    public String getItemName() { return itemName; }
    public String getDescription() { return description; }
    public String getApiPath() { return apiPath; }
}
