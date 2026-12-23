package com.teamify.profiling_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Titre et description affichés en haut de la page Swagger (facultatif). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI profilingOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Profiling Service API")
                .description("Profils étudiants, compétences et quiz de certification")
                .version("1.0.0"));
    }
}
