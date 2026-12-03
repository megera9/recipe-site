package com.recipes.api;

import com.recipes.dto.ApiError;
import com.recipes.dto.ProfileDto;
import com.recipes.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@PreAuthorize("isAuthenticated()")
@Tag(name = "Профиль", description = "Профиль текущего пользователя (связь 1 к 1 users — user_profiles)")
public class ProfileApiController {

    private final ProfileService service;

    public ProfileApiController(ProfileService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Мой профиль", description = "Логин, e-mail, роль и данные профиля")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Профиль"),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ProfileDto getMine() {
        return service.getMine();
    }

    @PutMapping
    @Operation(summary = "Изменить мой профиль", description = "Меняются только имя, город и «о себе»")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Профиль сохранён"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ProfileDto updateMine(@Valid @RequestBody ProfileDto dto) {
        return service.updateMine(dto);
    }
}
