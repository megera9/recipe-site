package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Категория блюд")
public class CategoryDto implements HasId {

    @Schema(description = "Идентификатор", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Название", example = "Супы")
    @NotBlank(message = "Введите название")
    @Size(min = 2, max = 100, message = "Название: от {min} до {max} символов")
    private String name;

    @Schema(description = "Описание", example = "Первые блюда: борщи, щи, крем-супы")
    @Size(max = 500, message = "Описание: не больше {max} символов")
    private String description;

    @Schema(description = "Количество рецептов в категории", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer recipeCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getRecipeCount() { return recipeCount; }
    public void setRecipeCount(Integer recipeCount) { this.recipeCount = recipeCount; }
}
