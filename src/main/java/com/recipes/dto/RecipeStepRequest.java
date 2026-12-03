package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Шаг приготовления при создании/изменении рецепта")
public class RecipeStepRequest {

    @Schema(description = "Текст шага", example = "Нарежьте картофель кубиками.")
    @NotBlank(message = "Опишите шаг")
    @Size(min = 3, max = 1000, message = "Шаг: от {min} до {max} символов")
    private String instruction;

    public RecipeStepRequest() {
    }

    public RecipeStepRequest(String instruction) {
        this.instruction = instruction;
    }

    public String getInstruction() { return instruction; }
    public void setInstruction(String instruction) { this.instruction = instruction; }
}
