
package com.esprit.microservice.apigeteway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {

        return builder.routes()

                // Microservice Gamification (Port 8083)
                .route("Gamification", r -> r
                        .path("/avatars/**")
                        .uri("http://localhost:8083"))

                // Microservice Group-Cours (Port 8084)
                .route("Group-Cours", r -> r
                        .path("/group-cours/**")
                        .uri("http://localhost:8084"))

                .build();
    }
}
