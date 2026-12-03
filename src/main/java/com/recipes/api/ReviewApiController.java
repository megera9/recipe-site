package com.recipes.api;

import com.recipes.dto.ApiError;
import com.recipes.dto.ReviewDto;
import com.recipes.dto.ReviewRequest;
import com.recipes.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Отзывы", description = "Отзывы и оценки к рецептам. Читать может любой, писать — любой вошедший пользователь")
public class ReviewApiController {

    private final ReviewService service;

    public ReviewApiController(ReviewService service) {
        this.service = service;
    }

    @GetMapping("/recipes/{recipeId}/reviews")
    @Operation(summary = "Отзывы к рецепту", description = "Список отзывов, новые сверху")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список отзывов"),
            @ApiResponse(responseCode = "404", description = "Рецепт не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<ReviewDto> getByRecipe(
            @Parameter(description = "id рецепта", example = "1") @PathVariable("recipeId") Long recipeId) {
        return service.findByRecipe(recipeId);
    }

    @PostMapping("/recipes/{recipeId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Оставить отзыв", description = "Для любого вошедшего пользователя. Оценка от 1 до 5.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Отзыв добавлен"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Рецепт не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ReviewDto create(@Parameter(description = "id рецепта", example = "1") @PathVariable("recipeId") Long recipeId,
                            @Valid @RequestBody ReviewRequest request) {
        return service.create(recipeId, request);
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Удалить отзыв", description = "Может автор отзыва или ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Отзыв удалён"),
            @ApiResponse(responseCode = "403", description = "Это не ваш отзыв",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Отзыв не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void delete(@Parameter(description = "id отзыва", example = "1") @PathVariable("id") Long id) {
        service.delete(id);
    }
}
