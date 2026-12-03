package com.recipes.service;

import com.recipes.dto.ReviewDto;
import com.recipes.dto.ReviewRequest;
import com.recipes.entity.Recipe;
import com.recipes.entity.Review;
import com.recipes.entity.User;
import com.recipes.exception.NotFoundException;
import com.recipes.repository.RecipeRepository;
import com.recipes.repository.ReviewRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RecipeRepository recipeRepository;
    private final CurrentUserService currentUserService;

    public ReviewService(ReviewRepository reviewRepository, RecipeRepository recipeRepository,
                         CurrentUserService currentUserService) {
        this.reviewRepository = reviewRepository;
        this.recipeRepository = recipeRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<ReviewDto> findByRecipe(Long recipeId) {
        if (!recipeRepository.existsById(recipeId)) {
            throw new NotFoundException("Рецепт с id " + recipeId + " не найден");
        }
        return reviewRepository.findByRecipeIdOrderByCreatedAtDesc(recipeId)
                .stream().map(Mappers::toReviewDto).toList();
    }

    public ReviewDto create(Long recipeId, ReviewRequest request) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NotFoundException("Рецепт с id " + recipeId + " не найден"));
        User user = currentUserService.getCurrentUser();

        Review review = new Review();
        review.setRecipe(recipe);
        review.setAuthor(user);
        review.setRating(request.getRating());
        review.setComment(request.getComment().trim());
        recipe.getReviews().add(review);
        return Mappers.toReviewDto(reviewRepository.save(review));
    }

    /** Удалить отзыв может его автор или администратор. */
    public void delete(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException("Отзыв с id " + reviewId + " не найден"));
        User user = currentUserService.getCurrentUser();
        boolean isOwner = review.getAuthor().getId().equals(user.getId());
        if (!isOwner && !currentUserService.isAdmin(user)) {
            throw new AccessDeniedException("Удалить отзыв может только его автор или администратор");
        }
        review.getRecipe().getReviews().remove(review);
        reviewRepository.delete(review);
    }
}
