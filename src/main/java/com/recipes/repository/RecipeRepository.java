package com.recipes.repository;

import com.recipes.entity.Recipe;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);

    List<Recipe> findByCategoryIdAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(Long categoryId, String title);

    List<Recipe> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Modifying
    @Query(value = "DELETE FROM user_favorites WHERE recipe_id = :recipeId", nativeQuery = true)
    void removeFromAllFavorites(@Param("recipeId") Long recipeId);
}
