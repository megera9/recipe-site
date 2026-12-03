package com.recipes.dto;

import com.recipes.entity.Difficulty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Данные для создания или изменения рецепта")
public class RecipeRequest {

    @Schema(description = "Название", example = "Борщ классический")
    @NotBlank(message = "Введите название")
    @Size(min = 3, max = 150, message = "Название: от {min} до {max} символов")
    private String title;

    @Schema(description = "Описание", example = "Наваристый борщ на говяжьем бульоне.")
    @NotBlank(message = "Введите описание")
    @Size(min = 10, max = 2000, message = "Описание: от {min} до {max} символов")
    private String description;

    @Schema(description = "Время приготовления, минут", example = "90")
    @NotNull(message = "Укажите время приготовления")
    @Min(value = 1, message = "Время должно быть не меньше {value} мин")
    @Max(value = 1440, message = "Время не может быть больше {value} мин (сутки)")
    private Integer cookingTimeMinutes;

    @Schema(description = "Количество порций", example = "4")
    @NotNull(message = "Укажите количество порций")
    @Min(value = 1, message = "Порций должно быть не меньше {value}")
    @Max(value = 50, message = "Порций не может быть больше {value}")
    private Integer servings;

    @Schema(description = "Сложность", example = "MEDIUM")
    @NotNull(message = "Выберите сложность")
    private Difficulty difficulty;

    @Schema(description = "Ссылка на фото (необязательно)", example = "https://example.com/borsch.jpg")
    @Size(max = 500, message = "Ссылка: не больше {max} символов")
    @Pattern(regexp = "^$|^https?://\\S+$", message = "Ссылка должна начинаться с http:// или https://")
    private String imageUrl;

    @Schema(description = "id категории", example = "1")
    @NotNull(message = "Выберите категорию")
    private Long categoryId;

    @Schema(description = "id кухни", example = "1")
    @NotNull(message = "Выберите кухню")
    private Long cuisineId;

    @Schema(description = "id тегов", example = "[1, 2]")
    private List<Long> tagIds = new ArrayList<>();

    @Schema(description = "Состав")
    @Valid
    @NotEmpty(message = "Добавьте хотя бы один ингредиент")
    private List<RecipeIngredientRequest> ingredients = new ArrayList<>();

    @Schema(description = "Шаги приготовления по порядку")
    @Valid
    @NotEmpty(message = "Добавьте хотя бы один шаг")
    private List<RecipeStepRequest> steps = new ArrayList<>();

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getCookingTimeMinutes() { return cookingTimeMinutes; }
    public void setCookingTimeMinutes(Integer cookingTimeMinutes) { this.cookingTimeMinutes = cookingTimeMinutes; }

    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }

    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Long getCuisineId() { return cuisineId; }
    public void setCuisineId(Long cuisineId) { this.cuisineId = cuisineId; }

    public List<Long> getTagIds() { return tagIds; }
    public void setTagIds(List<Long> tagIds) { this.tagIds = tagIds; }

    public List<RecipeIngredientRequest> getIngredients() { return ingredients; }
    public void setIngredients(List<RecipeIngredientRequest> ingredients) { this.ingredients = ingredients; }

    public List<RecipeStepRequest> getSteps() { return steps; }
    public void setSteps(List<RecipeStepRequest> steps) { this.steps = steps; }
}
