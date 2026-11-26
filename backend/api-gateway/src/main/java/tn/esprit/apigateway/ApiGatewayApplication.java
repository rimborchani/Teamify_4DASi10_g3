package tn.esprit.apigateway;

import config.LoadBalancerConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Bean;

import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@SpringBootApplication
@EnableDiscoveryClient
@LoadBalancerClient(name = "skills", configuration = LoadBalancerConfig.class)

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
                .build();
    }
}

