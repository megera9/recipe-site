package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Тег рецепта")
public class TagDto implements HasId {

    @Schema(description = "Идентификатор", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Название тега", example = "Быстро")
    @NotBlank(message = "Введите название")
    @Size(min = 2, max = 50, message = "Название: от {min} до {max} символов")
    private String name;

    @Schema(description = "Количество рецептов с этим тегом", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer recipeCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getRecipeCount() { return recipeCount; }
    public void setRecipeCount(Integer recipeCount) { this.recipeCount = recipeCount; }
}
