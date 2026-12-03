package com.recipes.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI recipesOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API сайта «Вкусно дома»")
                        .version("1.0")
                        .description("""
                                REST API сайта с рецептами. Через него сайт получает и сохраняет все данные.

                                Как войти: нажмите **Authorize** и введите логин/пароль (HTTP Basic),
                                например admin / admin123. Если вы уже вошли на сайте в этом браузере,
                                Swagger использует ту же сессию.

                                Чтение рецептов и справочников доступно без входа."""))
                .components(new Components()
                        .addSecuritySchemes("basicAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Логин и пароль пользователя сайта")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
