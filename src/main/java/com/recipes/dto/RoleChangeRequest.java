package com.recipes.dto;

import com.recipes.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Новая роль пользователя")
public class RoleChangeRequest {

    @Schema(description = "Роль", example = "AUTHOR")
    @NotNull(message = "Выберите роль")
    private Role role;

    public RoleChangeRequest() {
    }

    public RoleChangeRequest(Role role) {
        this.role = role;
    }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
