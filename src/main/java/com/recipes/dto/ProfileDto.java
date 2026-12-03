package com.recipes.dto;

import com.recipes.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Профиль текущего пользователя (связь 1 к 1 с пользователем)")
public class ProfileDto {

    @Schema(example = "user", accessMode = Schema.AccessMode.READ_ONLY)
    private String username;

    @Schema(example = "user@recipes.local", accessMode = Schema.AccessMode.READ_ONLY)
    private String email;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Role role;

    @Schema(description = "Отображаемое имя", example = "Анна")
    @Size(max = 100, message = "Имя: не больше {max} символов")
    private String displayName;

    @Schema(description = "Город", example = "Москва")
    @Size(max = 100, message = "Город: не больше {max} символов")
    private String city;

    @Schema(description = "О себе", example = "Люблю печь пироги")
    @Size(max = 1000, message = "Текст «о себе»: не больше {max} символов")
    private String about;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getAbout() { return about; }
    public void setAbout(String about) { this.about = about; }
}
