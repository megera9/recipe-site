package com.recipes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] REFERENCE_SECTIONS = {"categories", "cuisines", "ingredients", "units", "tags"};

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Цепочка для REST API (/api/**).
     * Вход: та же сессия, что и на сайте, или HTTP Basic (кнопка Authorize в Swagger).
     * Роли проверяются аннотациями @PreAuthorize в API-контроллерах.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurity(HttpSecurity http, ApiSecurityHandlers handlers) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/recipes/**", "/api/categories/**", "/api/cuisines/**",
                                "/api/ingredients/**", "/api/units/**", "/api/tags/**").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(handlers))
                // не запоминаем API-адреса для редиректа после входа на сайт
                .requestCache(cache -> cache.disable())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(handlers)
                        .accessDeniedHandler(handlers));
        return http.build();
    }

    /** Цепочка для страниц сайта. */
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurity(HttpSecurity http) throws Exception {
        String[] adminReferencePages = new String[REFERENCE_SECTIONS.length * 3];
        for (int i = 0; i < REFERENCE_SECTIONS.length; i++) {
            adminReferencePages[i * 3] = "/" + REFERENCE_SECTIONS[i] + "/new";
            adminReferencePages[i * 3 + 1] = "/" + REFERENCE_SECTIONS[i] + "/*/edit";
            adminReferencePages[i * 3 + 2] = "/" + REFERENCE_SECTIONS[i] + "/*/delete";
        }

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/", "/login", "/register", "/access-denied", "/error").permitAll()
                        // ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(adminReferencePages).hasRole("ADMIN")
                        // AUTHOR и ADMIN
                        .requestMatchers("/recipes/new", "/recipes/*/edit", "/recipes/*/delete")
                        .hasAnyRole("AUTHOR", "ADMIN")
                        // Просмотр — всем
                        .requestMatchers(HttpMethod.GET, "/recipes", "/recipes/*",
                                "/categories", "/cuisines", "/ingredients", "/units", "/tags").permitAll()
                        // Остальное (профиль, избранное, отзывы) — после входа
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", false)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/?logout")
                        .permitAll())
                // Страница "Доступ запрещён" вместо стандартной ошибки 403
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));
        return http.build();
    }
}
