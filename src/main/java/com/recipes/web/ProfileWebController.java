package com.recipes.web;

import com.recipes.client.ApiClient;
import com.recipes.client.ApiException;
import com.recipes.dto.ProfileDto;
import com.recipes.dto.RecipeShortDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileWebController {

    private final ApiClient api;

    public ProfileWebController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("profile", api.get("/api/profile", ProfileDto.class));
        return "profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@ModelAttribute("profile") ProfileDto form, BindingResult bindingResult,
                              Model model, RedirectAttributes redirect) {
        try {
            api.put("/api/profile", form, ProfileDto.class);
            redirect.addFlashAttribute("success", "Профиль сохранён");
            return "redirect:/profile";
        } catch (ApiException e) {
            if (e.getStatus() != 400) {
                throw e;
            }
            WebUtils.applyApiErrors(e, bindingResult);
            // логин/почту/роль подставляем заново — их нет в форме
            ProfileDto current = api.get("/api/profile", ProfileDto.class);
            form.setUsername(current.getUsername());
            form.setEmail(current.getEmail());
            form.setRole(current.getRole());
            return "profile";
        }
    }

    @GetMapping("/favorites")
    public String favorites(Model model) {
        model.addAttribute("recipes", api.getList("/api/favorites", ApiClient.params(), RecipeShortDto[].class));
        return "favorites";
    }
}
