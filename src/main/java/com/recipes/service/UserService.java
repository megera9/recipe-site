package com.recipes.service;

import com.recipes.dto.UserDto;
import com.recipes.entity.Role;
import com.recipes.entity.User;
import com.recipes.exception.BadRequestException;
import com.recipes.exception.NotFoundException;
import com.recipes.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Управление пользователями — только для администратора. */
@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public UserService(UserRepository userRepository, CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        return userRepository.findAllByOrderByIdAsc().stream().map(Mappers::toUserDto).toList();
    }

    public UserDto changeRole(Long userId, Role role) {
        User current = currentUserService.getCurrentUser();
        if (current.getId().equals(userId)) {
            throw new BadRequestException("role", "Нельзя менять роль самому себе");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден"));
        user.setRole(role);
        return Mappers.toUserDto(user);
    }
}
