package com.recipes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Данные для регистрации")
public class RegisterRequest {

    @Schema(description = "Логин (латиница, цифры, _)", example = "new_cook")
    @NotBlank(message = "Введите логин")
    @Size(min = 3, max = 50, message = "Логин: от {min} до {max} символов")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Логин может содержать только латинские буквы, цифры и _")
    private String username;

    @Schema(description = "Электронная почта", example = "cook@mail.ru")
    @NotBlank(message = "Введите e-mail")
    @Email(message = "Некорректный e-mail")
    @Size(max = 100, message = "E-mail: не больше {max} символов")
    private String email;

    @Schema(description = "Пароль", example = "secret123")
    @NotBlank(message = "Введите пароль")
    @Size(min = 6, max = 64, message = "Пароль: от {min} до {max} символов")
    private String password;

    @Schema(description = "Повтор пароля", example = "secret123")
    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
