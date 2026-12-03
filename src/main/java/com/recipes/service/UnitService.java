package com.recipes.service;

import com.recipes.dto.UnitDto;
import com.recipes.entity.Unit;
import com.recipes.exception.BadRequestException;
import com.recipes.exception.ConflictException;
import com.recipes.exception.NotFoundException;
import com.recipes.repository.RecipeIngredientRepository;
import com.recipes.repository.UnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UnitService {

    private final UnitRepository repository;
    private final RecipeIngredientRepository recipeIngredientRepository;

    public UnitService(UnitRepository repository, RecipeIngredientRepository recipeIngredientRepository) {
        this.repository = repository;
        this.recipeIngredientRepository = recipeIngredientRepository;
    }

    @Transactional(readOnly = true)
    public List<UnitDto> findAll(String search) {
        return repository.findByNameContainingIgnoreCaseOrderByNameAsc(Mappers.normalize(search))
                .stream().map(Mappers::toUnitDto).toList();
    }

    @Transactional(readOnly = true)
    public UnitDto findById(Long id) {
        return Mappers.toUnitDto(get(id));
    }

    public UnitDto create(UnitDto dto) {
        if (repository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new BadRequestException("name", "Такая единица измерения уже есть");
        }
        Unit unit = new Unit();
        fill(unit, dto);
        return Mappers.toUnitDto(repository.save(unit));
    }

    public UnitDto update(Long id, UnitDto dto) {
        Unit unit = get(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(dto.getName().trim(), id)) {
            throw new BadRequestException("name", "Такая единица измерения уже есть");
        }
        fill(unit, dto);
        return Mappers.toUnitDto(unit);
    }

    public void delete(Long id) {
        Unit unit = get(id);
        if (recipeIngredientRepository.existsByUnitId(id)) {
            throw new ConflictException("Нельзя удалить единицу «" + unit.getName()
                    + "»: она используется в рецептах");
        }
        repository.delete(unit);
    }

    private void fill(Unit unit, UnitDto dto) {
        unit.setName(dto.getName().trim());
        unit.setShortName(dto.getShortName().trim());
    }

    private Unit get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Единица измерения с id " + id + " не найдена"));
    }
}
