package com.recipes.web;

import com.recipes.client.ApiClient;
import com.recipes.client.ApiException;
import com.recipes.dto.RegisterRequest;
import com.recipes.dto.UserDto;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthWebController {

    private final ApiClient api;

    public AuthWebController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/login")
    public String login(Authentication auth) {
        if (WebUtils.isLoggedIn(auth)) {
            return "redirect:/";
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(@ModelAttribute("form") RegisterRequest form) {
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") RegisterRequest form, BindingResult bindingResult,
                           RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            UserDto created = api.post("/api/auth/register", form, UserDto.class);
            redirect.addFlashAttribute("success",
                    "Регистрация прошла успешно, " + created.getUsername() + "! Теперь войдите.");
            return "redirect:/login";
        } catch (ApiException e) {
            if (e.getStatus() != 400) {
                throw e;
            }
            WebUtils.applyApiErrors(e, bindingResult);
            return "register";
        }
    }
}
