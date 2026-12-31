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
                // SkillExchange
                .route("skillexchange", r -> r.path("/api/skills/**")
                        .uri("lb://skillexchange-service"))
                .route("skillexchange-docs", r -> r.path("/skillexchange/v3/api-docs")
                        .filters(f -> f.rewritePath("/skillexchange/v3/api-docs", "/v3/api-docs"))
                        .uri("lb://skillexchange-service"))

                // Profiling: Origin is removed to avoid the 403 from its CORS rules
                .route("profiling", r -> r.path("/api/auth/**", "/api/etudiants/**", "/api/admin/**")
                        .filters(f -> f.removeRequestHeader("Origin"))
                        .uri("lb://profiling-service"))
                .route("profiling-docs", r -> r.path("/profiling/v3/api-docs")
                        .filters(f -> f.rewritePath("/profiling/v3/api-docs", "/v3/api-docs"))
                        .uri("lb://profiling-service"))

                // Courses and groups
                .route("course-groups", r -> r.path("/api/courses/**", "/api/groups/**")
                        .uri("lb://course-group-service"))

                // ML-service
                .route("ml-service", r -> r.path("/api/ml/**")
                        .uri("lb://ML-SERVICE"))
                .route("ml-service-docs", r -> r.path("/ml/v3/api-docs")
                        .filters(f -> f.rewritePath("/ml/v3/api-docs", "/api/schema/"))
                        .uri("lb://ML-SERVICE"))

                .route("gamification", r -> r.path("/api/badges/**", "/api/student-badges/**", "/api/levels/**",
                                "/api/points/**", "/api/team-points/**", "/api/rules/**", "/api/events/**")
                        .filters(f -> f.removeRequestHeader("Origin"))
                        .uri("lb://gamification-service"))

                .route("analytics", r -> r.path("/analytics/**")
                        .filters(f -> f.removeRequestHeader("Origin"))
                        .uri("lb://analytics-service"))

                .route("feedback", r -> r.path("/api/feedback/**", "/api/interactionsociale/**", "/api/rapport/**")
                        .filters(f -> f.stripPrefix(1).removeRequestHeader("Origin"))
                        .uri("lb://feedback-service"))
                .build();
    }
}