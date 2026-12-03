package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Новый отзыв к рецепту")
public class ReviewRequest {

    @Schema(description = "Оценка от 1 до 5", example = "5")
    @NotNull(message = "Поставьте оценку")
    @Min(value = 1, message = "Оценка от 1 до 5")
    @Max(value = 5, message = "Оценка от 1 до 5")
    private Integer rating;

    @Schema(description = "Текст отзыва", example = "Очень вкусно, готовлю второй раз!")
    @NotBlank(message = "Напишите текст отзыва")
    @Size(min = 3, max = 1000, message = "Отзыв: от {min} до {max} символов")
    private String comment;

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
