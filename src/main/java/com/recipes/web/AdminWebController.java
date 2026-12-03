package com.recipes.web;

import com.recipes.client.ApiClient;
import com.recipes.client.ApiException;
import com.recipes.dto.RoleChangeRequest;
import com.recipes.dto.UserDto;
import com.recipes.entity.Role;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminWebController {

    private final ApiClient api;

    public AdminWebController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", api.getList("/api/users", ApiClient.params(), UserDto[].class));
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable("id") Long id, @RequestParam(name = "role") Role role,
                             RedirectAttributes redirect) {
        try {
            UserDto user = api.put("/api/users/{id}/role", new RoleChangeRequest(role), UserDto.class, id);
            redirect.addFlashAttribute("success",
                    "Пользователю " + user.getUsername() + " назначена роль «" + user.getRole().getDisplayName()
                            + "». Новая роль начнёт действовать после его повторного входа.");
        } catch (ApiException e) {
            if (e.getStatus() != 400 && e.getStatus() != 404) {
                throw e;
            }
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
