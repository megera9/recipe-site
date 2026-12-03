package com.recipes.api;

import com.recipes.dto.ApiError;
import com.recipes.dto.RegisterRequest;
import com.recipes.dto.UserDto;
import com.recipes.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Авторизация", description = "Регистрация и данные текущего пользователя")
public class AuthApiController {

    private final AuthService service;

    public AuthApiController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements // доступно без входа
    @Operation(summary = "Регистрация", description = "Создаёт пользователя с ролью USER. Пароль хранится в БД в виде BCrypt-хэша.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации, логин или e-mail заняты, пароли не совпадают",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public UserDto register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Кто я", description = "Данные текущего пользователя. Удобно проверять вход в Swagger.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Текущий пользователь"),
            @ApiResponse(responseCode = "401", description = "Не выполнен вход",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public UserDto me() {
        return service.me();
    }
}
