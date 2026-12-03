package com.recipes.api;

import com.recipes.dto.ApiError;
import com.recipes.dto.IngredientDto;
import com.recipes.service.IngredientService;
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
@RequestMapping("/api/ingredients")
@Tag(name = "Ингредиенты", description = "Справочник ингредиентов с калорийностью. Читать может любой, изменять — только ADMIN")
public class IngredientApiController {

    private final IngredientService service;

    public IngredientApiController(IngredientService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Список: ингредиенты", description = "Все записи по алфавиту. Параметр search — поиск по части названия.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список: ингредиенты")
    })
    public List<IngredientDto> getAll(
            @Parameter(description = "Часть названия для поиска", example = "карт")
            @RequestParam(name = "search", required = false) String search) {
        return service.findAll(search);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ингредиент по id", description = "Поиск по идентификатору")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ингредиент: найдено"),
            @ApiResponse(responseCode = "404", description = "Ингредиент: не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public IngredientDto getById(@Parameter(description = "id записи", example = "1") @PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ингредиент: создать", description = "Только для роли ADMIN. Название должно быть уникальным.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ингредиент: создано"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public IngredientDto create(@Valid @RequestBody IngredientDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ингредиент: изменить", description = "Только для роли ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ингредиент: изменено"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Ингредиент: не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public IngredientDto update(@Parameter(description = "id записи", example = "1") @PathVariable("id") Long id,
                              @Valid @RequestBody IngredientDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ингредиент: удалить", description = "Только для роли ADMIN. Нельзя удалить ингредиент, который используется в рецептах.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Ингредиент: удалено"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Ингредиент: не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Запись используется в рецептах",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void delete(@Parameter(description = "id записи", example = "1") @PathVariable("id") Long id) {
        service.delete(id);
    }
}
