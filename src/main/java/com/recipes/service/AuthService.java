package com.recipes.service;

import com.recipes.dto.RegisterRequest;
import com.recipes.dto.UserDto;
import com.recipes.entity.Role;
import com.recipes.entity.User;
import com.recipes.entity.UserProfile;
import com.recipes.exception.BadRequestException;
import com.recipes.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    /** Регистрация: новый пользователь всегда получает роль USER, пароль хэшируется BCrypt. */
    public UserDto register(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("confirmPassword", "Пароли не совпадают");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BadRequestException("username", "Такой логин уже занят");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("email", "Пользователь с таким e-mail уже есть");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);

        UserProfile profile = new UserProfile();
        profile.setDisplayName(username);
        user.setProfile(profile);

        return Mappers.toUserDto(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserDto me() {
        return Mappers.toUserDto(currentUserService.getCurrentUser());
    }
}
