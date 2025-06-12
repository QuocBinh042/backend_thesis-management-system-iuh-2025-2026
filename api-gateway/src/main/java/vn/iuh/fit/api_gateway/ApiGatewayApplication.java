package vn.iuh.fit.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;


@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }


    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder routeLocatorBuilder) {
        return routeLocatorBuilder.routes()
                .route(r -> r.path("/api/v1/auth/**")
                        .uri("lb://identity-service:8081"))
                .route(r -> r.path("/api/v1/user/**")
                        .uri("lb://identity-service:8081"))
                .route(r -> r.path("/api/v1/permissions/**")
                        .uri("lb://identity-service:8081"))
                .route(r -> r.path("/api/v1/roles/**")
                        .uri("lb://identity-service:8081"))
                .route(r -> r.path("/api/v1/file/**")
                        .uri("lb://file-service:8082"))
                .route(r -> r.path("/api/v1/thesis/**")
                        .uri("lb://thesis-service:8083"))
                .route(r -> r.path("/api/v1/notification/**")
                        .uri("lb://notification-service:8084"))
                .build();
    }
}
