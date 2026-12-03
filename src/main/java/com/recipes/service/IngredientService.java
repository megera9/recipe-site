package com.recipes.service;

import com.recipes.dto.IngredientDto;
import com.recipes.entity.Ingredient;
import com.recipes.exception.BadRequestException;
import com.recipes.exception.ConflictException;
import com.recipes.exception.NotFoundException;
import com.recipes.repository.IngredientRepository;
import com.recipes.repository.RecipeIngredientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class IngredientService {

    private final IngredientRepository repository;
    private final RecipeIngredientRepository recipeIngredientRepository;

    public IngredientService(IngredientRepository repository,
                             RecipeIngredientRepository recipeIngredientRepository) {
        this.repository = repository;
        this.recipeIngredientRepository = recipeIngredientRepository;
    }

    @Transactional(readOnly = true)
    public List<IngredientDto> findAll(String search) {
        return repository.findByNameContainingIgnoreCaseOrderByNameAsc(Mappers.normalize(search))
                .stream().map(Mappers::toIngredientDto).toList();
    }

    @Transactional(readOnly = true)
    public IngredientDto findById(Long id) {
        return Mappers.toIngredientDto(get(id));
    }

    public IngredientDto create(IngredientDto dto) {
        if (repository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new BadRequestException("name", "Такой ингредиент уже есть");
        }
        Ingredient ingredient = new Ingredient();
        fill(ingredient, dto);
        return Mappers.toIngredientDto(repository.save(ingredient));
    }

    public IngredientDto update(Long id, IngredientDto dto) {
        Ingredient ingredient = get(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(dto.getName().trim(), id)) {
            throw new BadRequestException("name", "Такой ингредиент уже есть");
        }
        fill(ingredient, dto);
        return Mappers.toIngredientDto(ingredient);
    }

    public void delete(Long id) {
        Ingredient ingredient = get(id);
        if (recipeIngredientRepository.existsByIngredientId(id)) {
            throw new ConflictException("Нельзя удалить ингредиент «" + ingredient.getName()
                    + "»: он используется в рецептах");
        }
        repository.delete(ingredient);
    }

    private void fill(Ingredient ingredient, IngredientDto dto) {
        ingredient.setName(dto.getName().trim());
        ingredient.setCaloriesPer100g(dto.getCaloriesPer100g());
    }

    private Ingredient get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ингредиент с id " + id + " не найден"));
    }
}
