package com.recipes.service;

import com.recipes.dto.CuisineDto;
import com.recipes.entity.Cuisine;
import com.recipes.exception.BadRequestException;
import com.recipes.exception.ConflictException;
import com.recipes.exception.NotFoundException;
import com.recipes.repository.CuisineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CuisineService {

    private final CuisineRepository repository;

    public CuisineService(CuisineRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CuisineDto> findAll(String search) {
        return repository.findByNameContainingIgnoreCaseOrderByNameAsc(Mappers.normalize(search))
                .stream().map(Mappers::toCuisineDto).toList();
    }

    @Transactional(readOnly = true)
    public CuisineDto findById(Long id) {
        return Mappers.toCuisineDto(get(id));
    }

    public CuisineDto create(CuisineDto dto) {
        if (repository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new BadRequestException("name", "Кухня с таким названием уже есть");
        }
        Cuisine cuisine = new Cuisine();
        fill(cuisine, dto);
        return Mappers.toCuisineDto(repository.save(cuisine));
    }

    public CuisineDto update(Long id, CuisineDto dto) {
        Cuisine cuisine = get(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(dto.getName().trim(), id)) {
            throw new BadRequestException("name", "Кухня с таким названием уже есть");
        }
        fill(cuisine, dto);
        return Mappers.toCuisineDto(cuisine);
    }

    public void delete(Long id) {
        Cuisine cuisine = get(id);
        if (!cuisine.getRecipes().isEmpty()) {
            throw new ConflictException("Нельзя удалить кухню «" + cuisine.getName()
                    + "»: к ней привязаны рецепты (" + cuisine.getRecipes().size() + ")");
        }
        repository.delete(cuisine);
    }

    private void fill(Cuisine cuisine, CuisineDto dto) {
        cuisine.setName(dto.getName().trim());
        cuisine.setCountry(dto.getCountry().trim());
    }

    private Cuisine get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Кухня с id " + id + " не найдена"));
    }
}
