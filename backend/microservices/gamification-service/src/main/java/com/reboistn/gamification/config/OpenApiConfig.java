/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.swagger.v3.oas.models.OpenAPI
 *  io.swagger.v3.oas.models.info.Info
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 */
package com.reboistn.gamification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI gamificationOpenAPI() {
        return new OpenAPI().info(new Info().title("Microservice Gamification").version("1.0").description("CRUD des 7 entit\u00e9s : \u00e9v\u00e9nements, r\u00e8gles, points, points d'\u00e9quipe, badges, badges \u00e9tudiants, niveaux"));
    }
}

