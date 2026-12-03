package com.recipes.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Строка состава рецепта")
public class RecipeIngredientDto {

    private Long ingredientId;
    @Schema(example = "Картофель")
    private String ingredientName;
    @Schema(example = "300")
    private BigDecimal amount;
    private Long unitId;
    @Schema(example = "г")
    private String unitShortName;

    public Long getIngredientId() { return ingredientId; }
    public void setIngredientId(Long ingredientId) { this.ingredientId = ingredientId; }

    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }

    public String getUnitShortName() { return unitShortName; }
    public void setUnitShortName(String unitShortName) { this.unitShortName = unitShortName; }

    /** Количество без лишних нулей: 300 вместо 300.00. */
    @JsonIgnore
    public String getAmountText() {
        return amount == null ? "" : amount.stripTrailingZeros().toPlainString();
    }
}
