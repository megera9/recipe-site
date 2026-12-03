package com.recipes.service;

import com.recipes.dto.RecipeDetailsDto;
import com.recipes.dto.RecipeIngredientRequest;
import com.recipes.dto.RecipeRequest;
import com.recipes.dto.RecipeShortDto;
import com.recipes.dto.RecipeStepRequest;
import com.recipes.entity.Recipe;
import com.recipes.entity.RecipeIngredient;
import com.recipes.entity.RecipeStep;
import com.recipes.entity.Tag;
import com.recipes.entity.User;
import com.recipes.exception.BadRequestException;
import com.recipes.exception.NotFoundException;
import com.recipes.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;
    private final CuisineRepository cuisineRepository;
    private final TagRepository tagRepository;
    private final IngredientRepository ingredientRepository;
    private final UnitRepository unitRepository;
    private final CurrentUserService currentUserService;

    public RecipeService(RecipeRepository recipeRepository, CategoryRepository categoryRepository,
                         CuisineRepository cuisineRepository, TagRepository tagRepository,
                         IngredientRepository ingredientRepository, UnitRepository unitRepository,
                         CurrentUserService currentUserService) {
        this.recipeRepository = recipeRepository;
        this.categoryRepository = categoryRepository;
        this.cuisineRepository = cuisineRepository;
        this.tagRepository = tagRepository;
        this.ingredientRepository = ingredientRepository;
        this.unitRepository = unitRepository;
        this.currentUserService = currentUserService;
    }

    /** Поиск по части названия и (необязательно) по категории. */
    @Transactional(readOnly = true)
    public List<RecipeShortDto> findAll(String search, Long categoryId) {
        String text = Mappers.normalize(search);
        List<Recipe> recipes = categoryId == null
                ? recipeRepository.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(text)
                : recipeRepository.findByCategoryIdAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(categoryId, text);
        return recipes.stream().map(Mappers::toRecipeShortDto).toList();
    }

    @Transactional(readOnly = true)
    public List<RecipeShortDto> findLatest(int limit) {
        int size = Math.max(1, Math.min(limit, 50));
        return recipeRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, size))
                .stream().map(Mappers::toRecipeShortDto).toList();
    }

    @Transactional(readOnly = true)
    public RecipeDetailsDto findById(Long id) {
        return Mappers.toRecipeDetailsDto(get(id));
    }

    public RecipeDetailsDto create(RecipeRequest request) {
        User author = currentUserService.getCurrentUser();
        Recipe recipe = new Recipe();
        recipe.setAuthor(author);
        apply(recipe, request);
        return Mappers.toRecipeDetailsDto(recipeRepository.save(recipe));
    }

    public RecipeDetailsDto update(Long id, RecipeRequest request) {
        Recipe recipe = get(id);
        checkCanModify(recipe);
        apply(recipe, request);
        recipeRepository.flush();
        return Mappers.toRecipeDetailsDto(recipe);
    }

    public void delete(Long id) {
        Recipe recipe = get(id);
        checkCanModify(recipe);
        recipeRepository.removeFromAllFavorites(id);
        recipeRepository.delete(recipe);
    }

    /** Изменять и удалять рецепт может только его автор или администратор. */
    private void checkCanModify(Recipe recipe) {
        User user = currentUserService.getCurrentUser();
        boolean isOwner = recipe.getAuthor().getId().equals(user.getId());
        if (!isOwner && !currentUserService.isAdmin(user)) {
            throw new AccessDeniedException("Изменять этот рецепт может только его автор или администратор");
        }
    }

    /** Переносит данные из запроса в сущность. Внешние ключи ищем по id в БД. */
    private void apply(Recipe recipe, RecipeRequest request) {
        recipe.setTitle(request.getTitle().trim());
        recipe.setDescription(request.getDescription().trim());
        recipe.setCookingTimeMinutes(request.getCookingTimeMinutes());
        recipe.setServings(request.getServings());
        recipe.setDifficulty(request.getDifficulty());
        recipe.setImageUrl(Mappers.blankToNull(request.getImageUrl()));

        recipe.setCategory(categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new BadRequestException("categoryId", "Выбранная категория не найдена")));
        recipe.setCuisine(cuisineRepository.findById(request.getCuisineId())
                .orElseThrow(() -> new BadRequestException("cuisineId", "Выбранная кухня не найдена")));

        // Теги (М к М)
        Set<Tag> tags = new LinkedHashSet<>();
        if (request.getTagIds() != null) {
            for (Long tagId : request.getTagIds()) {
                if (tagId == null) {
                    continue;
                }
                tags.add(tagRepository.findById(tagId)
                        .orElseThrow(() -> new BadRequestException("tagIds", "Тег с id " + tagId + " не найден")));
            }
        }
        recipe.getTags().clear();
        recipe.getTags().addAll(tags);

        // Состав (1 к М). Список очищаем и заполняем заново: orphanRemoval удалит старые строки.
        recipe.getIngredients().clear();
        List<RecipeIngredientRequest> ingredients = request.getIngredients();
        for (int i = 0; i < ingredients.size(); i++) {
            RecipeIngredientRequest row = ingredients.get(i);
            String prefix = "ingredients[" + i + "]";
            if (row == null) {
                throw new BadRequestException(prefix, "Пустая строка состава");
            }
            RecipeIngredient ri = new RecipeIngredient();
            ri.setRecipe(recipe);
            ri.setIngredient(ingredientRepository.findById(row.getIngredientId())
                    .orElseThrow(() -> new BadRequestException(prefix + ".ingredientId", "Ингредиент не найден")));
            ri.setUnit(unitRepository.findById(row.getUnitId())
                    .orElseThrow(() -> new BadRequestException(prefix + ".unitId", "Единица измерения не найдена")));
            ri.setAmount(row.getAmount());
            recipe.getIngredients().add(ri);
        }

        // Шаги (1 к М), нумеруем по порядку
        recipe.getSteps().clear();
        List<RecipeStepRequest> steps = request.getSteps();
        for (int i = 0; i < steps.size(); i++) {
            RecipeStepRequest row = steps.get(i);
            if (row == null) {
                throw new BadRequestException("steps[" + i + "]", "Пустой шаг");
            }
            RecipeStep step = new RecipeStep();
            step.setRecipe(recipe);
            step.setStepNumber(i + 1);
            step.setInstruction(row.getInstruction().trim());
            recipe.getSteps().add(step);
        }
    }

    private Recipe get(Long id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Рецепт с id " + id + " не найден"));
    }
}
