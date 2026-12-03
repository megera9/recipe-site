package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Единица измерения")
public class UnitDto implements HasId {

    @Schema(description = "Идентификатор", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Полное название", example = "Грамм")
    @NotBlank(message = "Введите название")
    @Size(min = 1, max = 50, message = "Название: от {min} до {max} символов")
    private String name;

    @Schema(description = "Сокращение", example = "г")
    @NotBlank(message = "Введите сокращение")
    @Size(min = 1, max = 15, message = "Сокращение: от {min} до {max} символов")
    private String shortName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getShortName() { return shortName; }
    public void setShortName(String shortName) { this.shortName = shortName; }
}
