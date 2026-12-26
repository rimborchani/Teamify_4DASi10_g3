package com.reboistn.gamification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI gamificationOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Microservice Gamification")
                .version("1.0")
                .description("CRUD des 7 entités : événements, règles, points, points d'équipe, badges, badges étudiants, niveaux"));
    }
}
