package com.recipes.service;

import com.recipes.dto.*;
import com.recipes.entity.*;

import java.util.Comparator;

/** Преобразование сущностей БД в DTO, которые отдаёт API. */
public final class Mappers {

    private Mappers() {
    }

    public static CategoryDto toCategoryDto(Category c) {
        CategoryDto d = new CategoryDto();
        d.setId(c.getId());
        d.setName(c.getName());
        d.setDescription(c.getDescription());
        d.setRecipeCount(c.getRecipes().size());
        return d;
    }

    public static CuisineDto toCuisineDto(Cuisine c) {
        CuisineDto d = new CuisineDto();
        d.setId(c.getId());
        d.setName(c.getName());
        d.setCountry(c.getCountry());
        d.setRecipeCount(c.getRecipes().size());
        return d;
    }

    public static IngredientDto toIngredientDto(Ingredient i) {
        IngredientDto d = new IngredientDto();
        d.setId(i.getId());
        d.setName(i.getName());
        d.setCaloriesPer100g(i.getCaloriesPer100g());
        return d;
    }

    public static UnitDto toUnitDto(Unit u) {
        UnitDto d = new UnitDto();
        d.setId(u.getId());
        d.setName(u.getName());
        d.setShortName(u.getShortName());
        return d;
    }

    public static TagDto toTagDto(Tag t) {
        TagDto d = new TagDto();
        d.setId(t.getId());
        d.setName(t.getName());
        d.setRecipeCount(t.getRecipes().size());
        return d;
    }

    public static RecipeShortDto toRecipeShortDto(Recipe r) {
        RecipeShortDto d = new RecipeShortDto();
        fillShort(d, r);
        return d;
    }

    public static RecipeDetailsDto toRecipeDetailsDto(Recipe r) {
        RecipeDetailsDto d = new RecipeDetailsDto();
        fillShort(d, r);
        for (RecipeIngredient ri : r.getIngredients()) {
            RecipeIngredientDto i = new RecipeIngredientDto();
            i.setIngredientId(ri.getIngredient().getId());
            i.setIngredientName(ri.getIngredient().getName());
            i.setAmount(ri.getAmount());
            i.setUnitId(ri.getUnit().getId());
            i.setUnitShortName(ri.getUnit().getShortName());
            d.getIngredients().add(i);
        }
        for (RecipeStep s : r.getSteps()) {
            RecipeStepDto sd = new RecipeStepDto();
            sd.setStepNumber(s.getStepNumber());
            sd.setInstruction(s.getInstruction());
            d.getSteps().add(sd);
        }
        r.getTags().stream()
                .sorted(Comparator.comparing(Tag::getName))
                .forEach(t -> {
                    TagDto td = new TagDto();
                    td.setId(t.getId());
                    td.setName(t.getName());
                    d.getTags().add(td);
                });
        return d;
    }

    private static void fillShort(RecipeShortDto d, Recipe r) {
        d.setId(r.getId());
        d.setTitle(r.getTitle());
        d.setDescription(r.getDescription());
        d.setCookingTimeMinutes(r.getCookingTimeMinutes());
        d.setServings(r.getServings());
        d.setDifficulty(r.getDifficulty());
        d.setImageUrl(r.getImageUrl());
        d.setCategoryId(r.getCategory().getId());
        d.setCategoryName(r.getCategory().getName());
        d.setCuisineId(r.getCuisine().getId());
        d.setCuisineName(r.getCuisine().getName());
        d.setAuthorId(r.getAuthor().getId());
        d.setAuthorName(r.getAuthor().getUsername());
        d.setCreatedAt(r.getCreatedAt());
        d.setReviewCount(r.getReviews().size());
        if (!r.getReviews().isEmpty()) {
            double avg = r.getReviews().stream().mapToInt(Review::getRating).average().orElse(0);
            d.setAverageRating(Math.round(avg * 10) / 10.0);
        }
    }

    public static ReviewDto toReviewDto(Review r) {
        ReviewDto d = new ReviewDto();
        d.setId(r.getId());
        d.setRecipeId(r.getRecipe().getId());
        d.setAuthorName(r.getAuthor().getUsername());
        d.setRating(r.getRating());
        d.setComment(r.getComment());
        d.setCreatedAt(r.getCreatedAt());
        return d;
    }

    public static UserDto toUserDto(User u) {
        UserDto d = new UserDto();
        d.setId(u.getId());
        d.setUsername(u.getUsername());
        d.setEmail(u.getEmail());
        d.setRole(u.getRole());
        d.setCreatedAt(u.getCreatedAt());
        d.setDisplayName(u.getProfile() != null ? u.getProfile().getDisplayName() : null);
        return d;
    }

    public static ProfileDto toProfileDto(User u) {
        ProfileDto d = new ProfileDto();
        d.setUsername(u.getUsername());
        d.setEmail(u.getEmail());
        d.setRole(u.getRole());
        UserProfile p = u.getProfile();
        if (p != null) {
            d.setDisplayName(p.getDisplayName());
            d.setCity(p.getCity());
            d.setAbout(p.getAbout());
        }
        return d;
    }

    /** null или пробелы -> пустая строка (для поиска "по всем"). */
    static String normalize(String search) {
        return search == null ? "" : search.trim();
    }

    static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
