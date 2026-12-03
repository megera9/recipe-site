package com.recipes.api;

import com.recipes.dto.ApiError;
import com.recipes.dto.TagDto;
import com.recipes.service.TagService;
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
@RequestMapping("/api/tags")
@Tag(name = "Теги", description = "Теги рецептов (связь М к М с рецептами). Читать может любой, изменять — только ADMIN")
public class TagApiController {

    private final TagService service;

    public TagApiController(TagService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Список: теги", description = "Все записи по алфавиту. Параметр search — поиск по части названия.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список: теги")
    })
    public List<TagDto> getAll(
            @Parameter(description = "Часть названия для поиска", example = "быстро")
            @RequestParam(name = "search", required = false) String search) {
        return service.findAll(search);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Тег по id", description = "Поиск по идентификатору")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Тег: найдено"),
            @ApiResponse(responseCode = "404", description = "Тег: не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TagDto getById(@Parameter(description = "id записи", example = "1") @PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Тег: создать", description = "Только для роли ADMIN. Название должно быть уникальным.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Тег: создано"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TagDto create(@Valid @RequestBody TagDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Тег: изменить", description = "Только для роли ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Тег: изменено"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Тег: не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TagDto update(@Parameter(description = "id записи", example = "1") @PathVariable("id") Long id,
                              @Valid @RequestBody TagDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Тег: удалить", description = "Только для роли ADMIN. Тег автоматически убирается из всех рецептов.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Тег: удалено"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Тег: не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Запись используется в рецептах",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void delete(@Parameter(description = "id записи", example = "1") @PathVariable("id") Long id) {
        service.delete(id);
    }
}
