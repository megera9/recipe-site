package com.recipes.service;

import com.recipes.dto.RecipeShortDto;
import com.recipes.entity.Recipe;
import com.recipes.entity.User;
import com.recipes.exception.NotFoundException;
import com.recipes.repository.RecipeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class FavoriteService {

    private final RecipeRepository recipeRepository;
    private final CurrentUserService currentUserService;

    public FavoriteService(RecipeRepository recipeRepository, CurrentUserService currentUserService) {
        this.recipeRepository = recipeRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<RecipeShortDto> findMine() {
        User user = currentUserService.getCurrentUser();
        return user.getFavorites().stream()
                .sorted(Comparator.comparing(Recipe::getTitle))
                .map(Mappers::toRecipeShortDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(Long recipeId) {
        User user = currentUserService.getCurrentUser();
        return user.getFavorites().stream().anyMatch(r -> r.getId().equals(recipeId));
    }

    public void add(Long recipeId) {
        User user = currentUserService.getCurrentUser();
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NotFoundException("Рецепт с id " + recipeId + " не найден"));
        user.getFavorites().add(recipe);
    }

    public void remove(Long recipeId) {
        User user = currentUserService.getCurrentUser();
        user.getFavorites().removeIf(r -> r.getId().equals(recipeId));
    }
}
