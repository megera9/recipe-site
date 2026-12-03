package com.recipes.web;

import com.recipes.client.ApiException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;

import java.util.Map;

public final class WebUtils {

    private WebUtils() {
    }

    public static boolean isLoggedIn(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }

    public static boolean hasRole(Authentication auth, String role) {
        return isLoggedIn(auth) && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    /**
     * Ошибки валидации, которые вернуло API (400), показываем у нужных полей формы.
     */
    public static void applyApiErrors(ApiException ex, BindingResult bindingResult) {
        Map<String, String> fieldErrors = ex.getError().getFieldErrors();
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            bindingResult.reject("api", ex.getMessage());
            return;
        }
        fieldErrors.forEach((field, message) -> {
            try {
                bindingResult.rejectValue(field, "api", message);
            } catch (RuntimeException notAFormField) {
                bindingResult.reject("api", message);
            }
        });
    }

    /** Пустая строка поиска -> null. */
    public static Long parseIdOrNull(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return Long.parseLong(id.trim());
    }
}
