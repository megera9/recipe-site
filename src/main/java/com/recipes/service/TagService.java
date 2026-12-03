package com.recipes.service;

import com.recipes.dto.TagDto;
import com.recipes.entity.Recipe;
import com.recipes.entity.Tag;
import com.recipes.exception.BadRequestException;
import com.recipes.exception.NotFoundException;
import com.recipes.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TagService {

    private final TagRepository repository;

    public TagService(TagRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TagDto> findAll(String search) {
        return repository.findByNameContainingIgnoreCaseOrderByNameAsc(Mappers.normalize(search))
                .stream().map(Mappers::toTagDto).toList();
    }

    @Transactional(readOnly = true)
    public TagDto findById(Long id) {
        return Mappers.toTagDto(get(id));
    }

    public TagDto create(TagDto dto) {
        if (repository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new BadRequestException("name", "Такой тег уже есть");
        }
        Tag tag = new Tag();
        tag.setName(dto.getName().trim());
        return Mappers.toTagDto(repository.save(tag));
    }

    public TagDto update(Long id, TagDto dto) {
        Tag tag = get(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(dto.getName().trim(), id)) {
            throw new BadRequestException("name", "Такой тег уже есть");
        }
        tag.setName(dto.getName().trim());
        return Mappers.toTagDto(tag);
    }

    /** Тег можно удалить всегда: сначала убираем его из рецептов (таблица recipe_tags). */
    public void delete(Long id) {
        Tag tag = get(id);
        for (Recipe recipe : tag.getRecipes()) {
            recipe.getTags().remove(tag);
        }
        tag.getRecipes().clear();
        repository.delete(tag);
    }

    private Tag get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Тег с id " + id + " не найден"));
    }
}
