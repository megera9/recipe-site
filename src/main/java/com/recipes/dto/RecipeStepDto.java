package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Шаг приготовления")
public class RecipeStepDto {

    @Schema(example = "1")
    private Integer stepNumber;
    @Schema(example = "Нарежьте картофель кубиками.")
    private String instruction;

    public Integer getStepNumber() { return stepNumber; }
    public void setStepNumber(Integer stepNumber) { this.stepNumber = stepNumber; }

    public String getInstruction() { return instruction; }
    public void setInstruction(String instruction) { this.instruction = instruction; }
}
