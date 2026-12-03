package com.recipes.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Строка состава рецепта при создании/изменении")
public class RecipeIngredientRequest {

    @Schema(description = "id ингредиента", example = "1")
    @NotNull(message = "Выберите ингредиент")
    private Long ingredientId;

    @Schema(description = "Количество", example = "300")
    @NotNull(message = "Укажите количество")
    @DecimalMin(value = "0.01", message = "Количество должно быть больше 0")
    @DecimalMax(value = "100000", message = "Слишком большое количество")
    private BigDecimal amount;

    @Schema(description = "id единицы измерения", example = "1")
    @NotNull(message = "Выберите единицу")
    private Long unitId;

    public Long getIngredientId() { return ingredientId; }
    public void setIngredientId(Long ingredientId) { this.ingredientId = ingredientId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }

    /** Пустая строка формы (ничего не выбрано и не введено). */
    @JsonIgnore
    public boolean isEmptyRow() {
        return ingredientId == null && amount == null && unitId == null;
    }
}
