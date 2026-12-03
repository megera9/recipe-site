package com.recipes.repository;

import com.recipes.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByRecipeIdOrderByCreatedAtDesc(Long recipeId);
}
