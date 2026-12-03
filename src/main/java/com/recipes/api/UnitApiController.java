package com.recipes.api;

import com.recipes.dto.ApiError;
import com.recipes.dto.UnitDto;
import com.recipes.service.UnitService;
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
@RequestMapping("/api/units")
@Tag(name = "Единицы измерения", description = "Справочник единиц измерения (г, мл, шт...). Читать может любой, изменять — только ADMIN")
public class UnitApiController {

    private final UnitService service;

    public UnitApiController(UnitService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Список: единицы измерения", description = "Все записи по алфавиту. Параметр search — поиск по части названия.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список: единицы измерения")
    })
    public List<UnitDto> getAll(
            @Parameter(description = "Часть названия для поиска", example = "грамм")
            @RequestParam(name = "search", required = false) String search) {
        return service.findAll(search);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Единица измерения по id", description = "Поиск по идентификатору")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Единица измерения: найдено"),
            @ApiResponse(responseCode = "404", description = "Единица измерения: не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public UnitDto getById(@Parameter(description = "id записи", example = "1") @PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Единица измерения: создать", description = "Только для роли ADMIN. Название должно быть уникальным.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Единица измерения: создано"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public UnitDto create(@Valid @RequestBody UnitDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Единица измерения: изменить", description = "Только для роли ADMIN")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Единица измерения: изменено"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Единица измерения: не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public UnitDto update(@Parameter(description = "id записи", example = "1") @PathVariable("id") Long id,
                              @Valid @RequestBody UnitDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Единица измерения: удалить", description = "Только для роли ADMIN. Нельзя удалить единицу, которая используется в рецептах.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Единица измерения: удалено"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Единица измерения: не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Запись используется в рецептах",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public void delete(@Parameter(description = "id записи", example = "1") @PathVariable("id") Long id) {
        service.delete(id);
    }
}
