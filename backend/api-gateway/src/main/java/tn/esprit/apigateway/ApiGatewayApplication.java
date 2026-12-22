
package tn.esprit.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {

        return builder.routes()

                // SkillExchange API
                .route("skillexchange", r -> r
                        .path("/api/skills/**")
                        .uri("lb://skillexchange-service"))

                // Swagger SkillExchange
                .route("skillexchange-docs", r -> r
                        .path("/skillexchange/v3/api-docs")
                        .filters(f -> f.rewritePath(
                                "/skillexchange/v3/api-docs",
                                "/v3/api-docs"
                        ))
                        .uri("lb://skillexchange-service"))

                // Gamification API
                .route("gamification", r -> r
                        .path("/api/gamification/**")
                        .filters(f -> f.rewritePath(
                                "/api/gamification/(?<segment>.*)",
                                "/${segment}"
                        ))
                        .uri("http://localhost:8083"))

                // Swagger Gamification
                .route("gamification-docs", r -> r
                        .path("/gamification/v3/api-docs")
                        .filters(f -> f.rewritePath(
                                "/gamification/v3/api-docs",
                                "/v3/api-docs"
                        ))
                        .uri("http://localhost:8083"))

                .build();
    }
}
