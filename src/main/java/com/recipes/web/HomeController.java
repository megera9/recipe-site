package com.recipes.web;

import com.recipes.client.ApiClient;
import com.recipes.dto.CategoryDto;
import com.recipes.dto.RecipeShortDto;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
public class HomeController {

    private final ApiClient api;

    public HomeController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<RecipeShortDto> latest = api.getList("/api/recipes/latest", ApiClient.params("limit", 6),
                RecipeShortDto[].class);
        List<CategoryDto> categories = api.getList("/api/categories", ApiClient.params(), CategoryDto[].class);
        model.addAttribute("latest", latest);
        model.addAttribute("categories", categories);
        return "index";
    }

    @RequestMapping("/access-denied")
    public String accessDenied(HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return "access-denied";
    }
}
