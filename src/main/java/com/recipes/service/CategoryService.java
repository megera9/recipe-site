package com.recipes.service;

import com.recipes.dto.CategoryDto;
import com.recipes.entity.Category;
import com.recipes.exception.BadRequestException;
import com.recipes.exception.ConflictException;
import com.recipes.exception.NotFoundException;
import com.recipes.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> findAll(String search) {
        return repository.findByNameContainingIgnoreCaseOrderByNameAsc(Mappers.normalize(search))
                .stream().map(Mappers::toCategoryDto).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(Long id) {
        return Mappers.toCategoryDto(get(id));
    }

    public CategoryDto create(CategoryDto dto) {
        String name = dto.getName().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("name", "Категория с таким названием уже есть");
        }
        Category category = new Category();
        fill(category, dto);
        return Mappers.toCategoryDto(repository.save(category));
    }

    public CategoryDto update(Long id, CategoryDto dto) {
        Category category = get(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(dto.getName().trim(), id)) {
            throw new BadRequestException("name", "Категория с таким названием уже есть");
        }
        fill(category, dto);
        return Mappers.toCategoryDto(category);
    }

    public void delete(Long id) {
        Category category = get(id);
        if (!category.getRecipes().isEmpty()) {
            throw new ConflictException("Нельзя удалить категорию «" + category.getName()
                    + "»: в ней есть рецепты (" + category.getRecipes().size() + ")");
        }
        repository.delete(category);
    }

    private void fill(Category category, CategoryDto dto) {
        category.setName(dto.getName().trim());
        category.setDescription(Mappers.blankToNull(dto.getDescription()));
    }

    private Category get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Категория с id " + id + " не найдена"));
    }
}
