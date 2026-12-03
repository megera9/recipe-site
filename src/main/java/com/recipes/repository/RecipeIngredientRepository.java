package com.recipes.repository;

import com.recipes.entity.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {

    boolean existsByIngredientId(Long ingredientId);

    boolean existsByUnitId(Long unitId);
}
