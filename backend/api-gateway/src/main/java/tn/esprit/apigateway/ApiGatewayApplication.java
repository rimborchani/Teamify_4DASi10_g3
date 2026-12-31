
package tn.esprit.apigateway;

import config.LoadBalancerConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
@LoadBalancerClients({
        @LoadBalancerClient(
                name = "skills",
                configuration = LoadBalancerConfig.class
        ),
        @LoadBalancerClient(
                name = "ML-SERVICE",
                configuration = LoadBalancerConfig.class
        )
})

public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("skillexchange", r -> r.path("/api/skills/**")
                        .uri("lb://skillexchange-service"))
                .route("skillexchange-docs", r -> r.path("/skillexchange/v3/api-docs")
                        .filters(f -> f.rewritePath("/skillexchange/v3/api-docs", "/v3/api-docs"))
                        .uri("lb://skillexchange-service"))

                // NEW: profiling endpoints
                .route("profiling", r -> r.path("/api/etudiants/**")
                        .uri("lb://profiling-service"))
                // NEW: profiling Swagger docs
                .route("profiling-docs", r -> r.path("/profiling/v3/api-docs")
                        .filters(f -> f.rewritePath("/profiling/v3/api-docs", "/v3/api-docs"))
                        .uri("lb://profiling-service"))

                // Route ML-service
                .route("ml-service", r -> r.path("/api/ml/**")
                        .uri("lb://ML-SERVICE"))

                // Documentation Swagger ML-service
                .route("ml-service-docs", r -> r.path("/ml/v3/api-docs")
                        .filters(f -> f.rewritePath(
                                "/ml/v3/api-docs", "/api/schema/"))
                        .uri("lb://ML-SERVICE"))

                // CourseGroups MS3
                .route("coursegroups-service", r -> r.path(
                        "/api/courses/**",
                        "/api/groups/**"
                ).uri("lb://COURSE-GROUP-SERVICE"))

                // Swagger CourseGroups MS3
                .route("coursegroups-docs", r -> r.path("/coursegroups/v3/api-docs")
                        .filters(f -> f.rewritePath(
                                "/coursegroups/v3/api-docs", "/v3/api-docs"))
                        .uri("lb://COURSE-GROUP-SERVICE"))


                .route("feedback-service", r -> r.path(
                                "/api/feedback/**",
                                "/api/interactionsociale/**",
                                "/api/rapport/**"
                        )
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://FEEDBACK-SERVICE"))

                .route("feedback-service-docs", r -> r.path("/feedback-service/v3/api-docs")
                        .filters(f -> f.rewritePath(
                                "/feedback-service/v3/api-docs",
                                "/v3/api-docs"))
                        .uri("lb://FEEDBACK-SERVICE"))


                .build();

    }
}

