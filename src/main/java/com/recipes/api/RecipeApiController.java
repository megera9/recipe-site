package com.recipes.api;

import com.recipes.dto.ApiError;
import com.recipes.dto.RecipeDetailsDto;
import com.recipes.dto.RecipeRequest;
import com.recipes.dto.RecipeShortDto;
import com.recipes.service.RecipeService;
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
@RequestMapping("/api/recipes")
@Tag(name = "Рецепты", description = "Рецепты с составом, шагами и тегами. Создавать могут AUTHOR и ADMIN, "
        + "изменять и удалять — автор рецепта или ADMIN")
public class RecipeApiController {

    private final RecipeService service;

    public RecipeApiController(RecipeService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Список рецептов", description = "Поиск по части названия и фильтр по категории. Без параметров — все рецепты, новые сверху.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список рецептов"),
            @ApiResponse(responseCode = "400", description = "Неверный формат параметра",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<RecipeShortDto> getAll(
            @Parameter(description = "Часть названия", example = "борщ")
            @RequestParam(name = "search", required = false) String search,
            @Parameter(description = "id категории", example = "1")
            @RequestParam(name = "categoryId", required = false) Long categoryId) {
        return service.findAll(search, categoryId);
    }

    @GetMapping("/latest")
    @Operation(summary = "Новые рецепты", description = "Последние добавленные рецепты (для главной страницы)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список рецептов")
    })
    public List<RecipeShortDto> getLatest(
            @Parameter(description = "Сколько рецептов вернуть (1–50)", example = "6")
            @RequestParam(name = "limit", defaultValue = "6") int limit) {
        return service.findLatest(limit);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Рецепт по id", description = "Полная информация: состав, шаги, теги, средняя оценка")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Рецепт найден"),
            @ApiResponse(responseCode = "404", description = "Рецепт не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public RecipeDetailsDto getById(@Parameter(description = "id рецепта", example = "1") @PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('AUTHOR', 'ADMIN')")
    @Operation(summary = "Создать рецепт", description = "Для ролей AUTHOR и ADMIN. Автором становится текущий пользователь.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Рецепт создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации или не найден связанный справочник",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public RecipeDetailsDto create(@Valid @RequestBody RecipeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('AUTHOR', 'ADMIN')")
    @Operation(summary = "Изменить рецепт", description = "Может только автор рецепта или ADMIN. Состав и шаги заменяются целиком.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Рецепт изменён"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Это не ваш рецепт",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Рецепт не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public RecipeDetailsDto update(@Parameter(description = "id рецепта", example = "1") @PathVariable("id") Long id,
                                   @Valid @RequestBody RecipeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('AUTHOR', 'ADMIN')")
    @Operation(summary = "Удалить рецепт", description = "Может только автор рецепта или ADMIN. Удаляются также отзывы и строки состава.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Рецепт удалён"),
            @ApiResponse(responseCode = "403", description = "Это не ваш рецепт",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Рецепт не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void delete(@Parameter(description = "id рецепта", example = "1") @PathVariable("id") Long id) {
        service.delete(id);
    }
}
