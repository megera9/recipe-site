package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Ингредиент")
public class IngredientDto implements HasId {

    @Schema(description = "Идентификатор", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Название", example = "Картофель")
    @NotBlank(message = "Введите название")
    @Size(min = 2, max = 100, message = "Название: от {min} до {max} символов")
    private String name;

    @Schema(description = "Калорийность на 100 г, ккал", example = "77")
    @NotNull(message = "Укажите калорийность")
    @Min(value = 0, message = "Калорийность не может быть отрицательной")
    @Max(value = 900, message = "Калорийность не может быть больше {value} ккал на 100 г")
    private Integer caloriesPer100g;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getCaloriesPer100g() { return caloriesPer100g; }
    public void setCaloriesPer100g(Integer caloriesPer100g) { this.caloriesPer100g = caloriesPer100g; }
}
