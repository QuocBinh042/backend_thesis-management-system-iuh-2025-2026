package vn.iuh.fit.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// TEMPORARILY DISABLED - Redis rate limiter imports
//import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
//import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
//import reactor.core.publisher.Mono;

@SpringBootApplication
public class ApiGatewayApplication {

        public static void main(String[] args) {
                SpringApplication.run(ApiGatewayApplication.class, args);
        }

        @Bean
        public RouteLocator routeLocator(RouteLocatorBuilder routeLocatorBuilder) {
                return routeLocatorBuilder.routes()
                                // REDIS RATE LIMITER TEMPORARILY DISABLED - Uncomment when Redis is available
                                .route(r -> r.path("/api/v1/auth/**")
                                                // .filters(f -> f.requestRateLimiter(
                                                // c -> c.setRateLimiter(redisRateLimiter())
                                                // .setKeyResolver(userIdKeyResolver())))
                                                .uri("lb://identity-service:8081"))
                                .route(r -> r.path("/api/v1/users/**")
                                                // .filters(f -> f.requestRateLimiter(
                                                // c -> c.setRateLimiter(redisRateLimiter())
                                                // .setKeyResolver(userIdKeyResolver())))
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
                                .route(r -> r.path("/api/v1/documents/**")
                                                .uri("lb://document-service:8082"))
                                .route(r -> r.path("/api/v1/permissions/**")
                                                .uri("lb://document-service:8082"))
                                .route(r -> r.path("/api/v1/folders/**")
                                                .uri("lb://document-service:8082"))
                                .route(r -> r.path("/api/v1/document-types/**")
                                                .uri("lb://document-service:8082"))
                                .route(r -> r.path("/api/v1/objects/**")
                                                .uri("lb://document-service:8082"))
                                .route(r -> r.path("/api/v1/document-versions/**")
                                                .uri("lb://document-service:8082"))
                                .route(r -> r.path("/api/v1/folders/**")
                                                .uri("lb://document-service:8082"))
                                .route(r -> r.path("/api/v1/tags/**")
                                                .uri("lb://document-service:8082"))
                                .route(r -> r.path("/api/v1/document-tags/**")
                                                .uri("lb://document-service:8082"))
                                .route(r -> r.path("/api/v1/trash/**")
                                                .uri("lb://document-service:8085"))
                                .build();
        }

        // REDIS RATE LIMITER BEANS - TEMPORARILY DISABLED
        // Uncomment these beans when Redis is available and RedisConfig is enabled
        // @Bean
        // public RedisRateLimiter redisRateLimiter() {
        // return new RedisRateLimiter(40, 80, 1);
        // }
        //
        // @Bean
        // public KeyResolver userIdKeyResolver() {
        // return exchange -> {
        // String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
        // System.out.println("KeyResolver - userId = " + userId);
        // return Mono.justOrEmpty(userId).defaultIfEmpty("anonymous");
        // };
        // }

}
