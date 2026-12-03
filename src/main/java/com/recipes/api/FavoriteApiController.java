package com.recipes.api;

import com.recipes.dto.ApiError;
import com.recipes.dto.RecipeShortDto;
import com.recipes.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@PreAuthorize("isAuthenticated()")
@Tag(name = "Избранное", description = "Избранные рецепты текущего пользователя (связь М к М users — recipes)")
public class FavoriteApiController {

    private final FavoriteService service;

    public FavoriteApiController(FavoriteService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Мои избранные рецепты", description = "Список избранного текущего пользователя")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список рецептов"),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<RecipeShortDto> getMine() {
        return service.findMine();
    }

    @GetMapping("/{recipeId}/status")
    @Operation(summary = "Рецепт в избранном?", description = "true — рецепт уже в избранном у текущего пользователя")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "true или false"),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public boolean isFavorite(@Parameter(description = "id рецепта", example = "1") @PathVariable("recipeId") Long recipeId) {
        return service.isFavorite(recipeId);
    }

    @PostMapping("/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Добавить в избранное", description = "Повторное добавление ничего не меняет")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Добавлено"),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Рецепт не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void add(@Parameter(description = "id рецепта", example = "1") @PathVariable("recipeId") Long recipeId) {
        service.add(recipeId);
    }

    @DeleteMapping("/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Убрать из избранного", description = "Если рецепта не было в избранном, ничего не происходит")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Убрано"),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void remove(@Parameter(description = "id рецепта", example = "1") @PathVariable("recipeId") Long recipeId) {
        service.remove(recipeId);
    }
}
