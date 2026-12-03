package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Рецепт полностью: состав, шаги, теги")
public class RecipeDetailsDto extends RecipeShortDto {

    private List<RecipeIngredientDto> ingredients = new ArrayList<>();
    private List<RecipeStepDto> steps = new ArrayList<>();
    private List<TagDto> tags = new ArrayList<>();

    public List<RecipeIngredientDto> getIngredients() { return ingredients; }
    public void setIngredients(List<RecipeIngredientDto> ingredients) { this.ingredients = ingredients; }

    public List<RecipeStepDto> getSteps() { return steps; }
    public void setSteps(List<RecipeStepDto> steps) { this.steps = steps; }

    public List<TagDto> getTags() { return tags; }
    public void setTags(List<TagDto> tags) { this.tags = tags; }
}
