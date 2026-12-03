package com.recipes.service;

import com.recipes.dto.ProfileDto;
import com.recipes.entity.User;
import com.recipes.entity.UserProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Профиль пользователя: связь 1 к 1 (users — user_profiles). */
@Service
@Transactional
public class ProfileService {

    private final CurrentUserService currentUserService;

    public ProfileService(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public ProfileDto getMine() {
        return Mappers.toProfileDto(currentUserService.getCurrentUser());
    }

    public ProfileDto updateMine(ProfileDto dto) {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = user.getProfile();
        if (profile == null) {
            profile = new UserProfile();
            user.setProfile(profile);
        }
        profile.setDisplayName(Mappers.blankToNull(dto.getDisplayName()));
        profile.setCity(Mappers.blankToNull(dto.getCity()));
        profile.setAbout(Mappers.blankToNull(dto.getAbout()));
        return Mappers.toProfileDto(user);
    }
}
