package com.recipes.web;

import com.recipes.client.ApiClient;
import com.recipes.client.ApiException;
import com.recipes.dto.*;
import com.recipes.entity.Difficulty;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@Controller
@RequestMapping("/recipes")
public class RecipeWebController {

    private final ApiClient api;

    public RecipeWebController(ApiClient api) {
        this.api = api;
    }

    @GetMapping
    public String list(@RequestParam(name = "search", required = false) String search,
                       @RequestParam(name = "categoryId", required = false) Long categoryId,
                       @RequestParam(name = "id", required = false) String id,
                       Model model) {
        if (id != null && !id.isBlank()) {
            try {
                Long recipeId = WebUtils.parseIdOrNull(id);
                api.get("/api/recipes/{id}", RecipeShortDto.class, recipeId);
                return "redirect:/recipes/" + recipeId;
            } catch (NumberFormatException e) {
                model.addAttribute("error", "Id должен быть целым числом");
            } catch (ApiException e) {
                if (e.getStatus() != 404) {
                    throw e;
                }
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("recipes", api.getList("/api/recipes",
                ApiClient.params("search", search, "categoryId", categoryId), RecipeShortDto[].class));
        model.addAttribute("categories", api.getList("/api/categories", ApiClient.params(), CategoryDto[].class));
        model.addAttribute("search", search);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("id", id);
        return "recipes/list";
    }

    // ===================== Просмотр рецепта =====================

    @GetMapping("/{id}")
    public String details(@PathVariable("id") Long id, Authentication auth, Model model) {
        RecipeDetailsDto recipe = api.get("/api/recipes/{id}", RecipeDetailsDto.class, id);
        boolean loggedIn = WebUtils.isLoggedIn(auth);
        boolean isAdmin = WebUtils.hasRole(auth, "ADMIN");

        model.addAttribute("recipe", recipe);
        model.addAttribute("reviews", api.getList("/api/recipes/{id}/reviews", ApiClient.params(),
                ReviewDto[].class, id));
        model.addAttribute("canEdit", canEdit(auth, recipe));
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("currentUser", loggedIn ? auth.getName() : null);
        model.addAttribute("isFavorite", loggedIn
                && Boolean.TRUE.equals(api.get("/api/favorites/{id}/status", Boolean.class, id)));
        if (!model.containsAttribute("review")) {
            model.addAttribute("review", new ReviewRequest());
        }
        return "recipes/details";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        RecipeRequest form = new RecipeRequest();
        form.getIngredients().add(new RecipeIngredientRequest());
        form.getSteps().add(new RecipeStepRequest());
        return showForm(form, null, model);
    }

    @PostMapping("/new")
    public String create(@ModelAttribute("recipe") RecipeRequest form, BindingResult bindingResult, Model model) {
        return save(form, bindingResult, null, model);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Authentication auth, Model model) {
        RecipeDetailsDto recipe = api.get("/api/recipes/{id}", RecipeDetailsDto.class, id);
        if (!canEdit(auth, recipe)) {
            model.addAttribute("message", "Редактировать рецепт может только его автор или администратор");
            return "access-denied";
        }
        return showForm(toForm(recipe), id, model);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id, @ModelAttribute("recipe") RecipeRequest form,
                         BindingResult bindingResult, Model model) {
        return save(form, bindingResult, id, model);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirect) {
        api.delete("/api/recipes/{id}", id);
        redirect.addFlashAttribute("success", "Рецепт удалён");
        return "redirect:/recipes";
    }

    @PostMapping("/{id}/reviews")
    public String addReview(@PathVariable("id") Long id, @ModelAttribute("review") ReviewRequest review,
                            BindingResult bindingResult, RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                api.post("/api/recipes/{id}/reviews", review, ReviewDto.class, id);
                redirect.addFlashAttribute("success", "Спасибо за отзыв!");
                return "redirect:/recipes/" + id + "#reviews";
            } catch (ApiException e) {
                if (e.getStatus() != 400) {
                    throw e;
                }
                WebUtils.applyApiErrors(e, bindingResult);
            }
        }

        redirect.addFlashAttribute("org.springframework.validation.BindingResult.review", bindingResult);
        redirect.addFlashAttribute("review", review);
        return "redirect:/recipes/" + id + "#reviews";
    }

    @PostMapping("/{id}/reviews/{reviewId}/delete")
    public String deleteReview(@PathVariable("id") Long id, @PathVariable("reviewId") Long reviewId,
                               RedirectAttributes redirect) {
        api.delete("/api/reviews/{reviewId}", reviewId);
        redirect.addFlashAttribute("success", "Отзыв удалён");
        return "redirect:/recipes/" + id + "#reviews";
    }

    @PostMapping("/{id}/favorite")
    public String toggleFavorite(@PathVariable("id") Long id,
                                 @RequestParam(name = "action") String action,
                                 RedirectAttributes redirect) {
        if ("remove".equals(action)) {
            api.delete("/api/favorites/{id}", id);
            redirect.addFlashAttribute("success", "Рецепт убран из избранного");
        } else {
            api.postEmpty("/api/favorites/{id}", id);
            redirect.addFlashAttribute("success", "Рецепт добавлен в избранное");
        }
        return "redirect:/recipes/" + id;
    }


    private String save(RecipeRequest form, BindingResult bindingResult, Long id, Model model) {
        if (bindingResult.hasErrors()) {
            return showForm(form, id, model);
        }

        form.getIngredients().removeIf(row -> row == null || row.isEmptyRow());
        form.getSteps().removeIf(row -> row == null
                || row.getInstruction() == null || row.getInstruction().isBlank());
        if (form.getTagIds() != null) {
            form.getTagIds().removeIf(Objects::isNull);
        }
        try {
            RecipeDetailsDto saved = id == null
                    ? api.post("/api/recipes", form, RecipeDetailsDto.class)
                    : api.put("/api/recipes/{id}", form, RecipeDetailsDto.class, id);
            return "redirect:/recipes/" + saved.getId();
        } catch (ApiException e) {
            if (e.getStatus() != 400) {
                throw e;
            }
            WebUtils.applyApiErrors(e, bindingResult);
            return showForm(form, id, model);
        }
    }

    private String showForm(RecipeRequest form, Long id, Model model) {
        if (form.getIngredients().isEmpty()) {
            form.getIngredients().add(new RecipeIngredientRequest());
        }
        if (form.getSteps().isEmpty()) {
            form.getSteps().add(new RecipeStepRequest());
        }
        model.addAttribute("recipe", form);
        model.addAttribute("recipeId", id);
        model.addAttribute("pageTitle", id == null ? "Новый рецепт" : "Редактирование рецепта");
        // Для внешних ключей пользователь выбирает понятные названия, а не id (ПР5)
        model.addAttribute("allCategories", api.getList("/api/categories", ApiClient.params(), CategoryDto[].class));
        model.addAttribute("allCuisines", api.getList("/api/cuisines", ApiClient.params(), CuisineDto[].class));
        model.addAttribute("allIngredients", api.getList("/api/ingredients", ApiClient.params(), IngredientDto[].class));
        model.addAttribute("allUnits", api.getList("/api/units", ApiClient.params(), UnitDto[].class));
        model.addAttribute("allTags", api.getList("/api/tags", ApiClient.params(), TagDto[].class));
        model.addAttribute("difficulties", Difficulty.values());
        return "recipes/form";
    }

    private RecipeRequest toForm(RecipeDetailsDto recipe) {
        RecipeRequest form = new RecipeRequest();
        form.setTitle(recipe.getTitle());
        form.setDescription(recipe.getDescription());
        form.setCookingTimeMinutes(recipe.getCookingTimeMinutes());
        form.setServings(recipe.getServings());
        form.setDifficulty(recipe.getDifficulty());
        form.setImageUrl(recipe.getImageUrl());
        form.setCategoryId(recipe.getCategoryId());
        form.setCuisineId(recipe.getCuisineId());
        recipe.getTags().forEach(t -> form.getTagIds().add(t.getId()));
        recipe.getIngredients().forEach(i -> {
            RecipeIngredientRequest row = new RecipeIngredientRequest();
            row.setIngredientId(i.getIngredientId());
            row.setAmount(i.getAmount());
            row.setUnitId(i.getUnitId());
            form.getIngredients().add(row);
        });
        recipe.getSteps().forEach(s -> form.getSteps().add(new RecipeStepRequest(s.getInstruction())));
        return form;
    }

    private boolean canEdit(Authentication auth, RecipeShortDto recipe) {
        if (WebUtils.hasRole(auth, "ADMIN")) {
            return true;
        }
        return WebUtils.hasRole(auth, "AUTHOR") && auth.getName().equals(recipe.getAuthorName());
    }
}
