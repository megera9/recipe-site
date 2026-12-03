package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Кухня (национальная кухня)")
public class CuisineDto implements HasId {

    @Schema(description = "Идентификатор", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Название кухни", example = "Итальянская")
    @NotBlank(message = "Введите название")
    @Size(min = 2, max = 100, message = "Название: от {min} до {max} символов")
    private String name;

    @Schema(description = "Страна", example = "Италия")
    @NotBlank(message = "Введите страну")
    @Size(min = 2, max = 100, message = "Страна: от {min} до {max} символов")
    private String country;

    @Schema(description = "Количество рецептов этой кухни", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer recipeCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Integer getRecipeCount() { return recipeCount; }
    public void setRecipeCount(Integer recipeCount) { this.recipeCount = recipeCount; }
}
