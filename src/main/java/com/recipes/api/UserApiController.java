package com.recipes.api;

import com.recipes.dto.ApiError;
import com.recipes.dto.RoleChangeRequest;
import com.recipes.dto.UserDto;
import com.recipes.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Пользователи", description = "Управление пользователями и ролями — только ADMIN")
public class UserApiController {

    private final UserService service;

    public UserApiController(UserService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Все пользователи", description = "Список пользователей с ролями (без паролей)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список пользователей"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<UserDto> getAll() {
        return service.findAll();
    }

    @PutMapping("/{id}/role")
    @Operation(summary = "Изменить роль пользователя", description = "USER, AUTHOR или ADMIN. Свою роль менять нельзя.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Роль изменена"),
            @ApiResponse(responseCode = "400", description = "Неверная роль или попытка изменить свою роль",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public UserDto changeRole(@Parameter(description = "id пользователя", example = "2") @PathVariable("id") Long id,
                              @Valid @RequestBody RoleChangeRequest request) {
        return service.changeRole(id, request.getRole());
    }
}
