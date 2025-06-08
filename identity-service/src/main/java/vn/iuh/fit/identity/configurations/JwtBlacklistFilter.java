//package vn.iuh.fit.identity.configurations;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.redis.core.ReactiveRedisTemplate;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import org.springframework.web.server.WebFilter;
//import org.springframework.web.server.WebFilterChain;
//import reactor.core.publisher.Mono;
//
//import java.nio.charset.StandardCharsets;
//import java.time.Instant;
//import java.util.Map;
//
//@Component
//@RequiredArgsConstructor
//public class JwtBlacklistFilter implements WebFilter {
//
//    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;
//    private final RedisKeyBuilder redisKeyBuilder;
//
//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
//        return exchange.getPrincipal()
//                .cast(JwtAuthenticationToken.class)
//                .flatMap(auth -> {
//                    Jwt jwt = auth.getToken();
//                    String jti = jwt.getId();
//                    String sub = jwt.getSubject();
//
//                    if (jti == null || sub == null) {
//                        return chain.filter(exchange);
//                    }
//
//                    String refreshKey = redisKeyBuilder.refreshBlacklistKey(sub, jti);
//                    String logoutKey = redisKeyBuilder.logoutBlacklistKey(sub, jti);
//
//                    return reactiveRedisTemplate.hasKey(refreshKey)
//                            .flatMap(isRefreshBlacklisted -> {
//                                if (Boolean.TRUE.equals(isRefreshBlacklisted)) {
//                                    return buildProblemDetails(exchange, "Token is blacklisted (refresh)", HttpStatus.UNAUTHORIZED);
//                                }
//                                return reactiveRedisTemplate.hasKey(logoutKey)
//                                        .flatMap(isLogoutBlacklisted -> {
//                                            if (Boolean.TRUE.equals(isLogoutBlacklisted)) {
//                                                return buildProblemDetails(exchange, "Token is blacklisted (logout)", HttpStatus.UNAUTHORIZED);
//                                            }
//                                            return chain.filter(exchange);
//                                        });
//                            });
//                })
//                .switchIfEmpty(chain.filter(exchange));
//    }
//
//    private Mono<Void> buildProblemDetails(ServerWebExchange exchange, String detail, HttpStatus status) {
//        if (exchange.getResponse().isCommitted()) {
//            return Mono.empty();
//        }
//
//        exchange.getResponse().setStatusCode(status);
//        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);
//
//        Map<String, Object> body = Map.of(
//                "type", "https://example.com/probs/blacklisted-token",
//                "title", "Unauthorized",
//                "status", status.value(),
//                "detail", detail,
//                "timestamp", Instant.now().toString()
//        );
//
//        byte[] jsonBytes = toJsonBytes(body);
//        return exchange.getResponse()
//                .writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(jsonBytes)));
//    }
//
//    private byte[] toJsonBytes(Map<String, Object> body) {
//        try {
//            return new com.fasterxml.jackson.databind.ObjectMapper()
//                    .writeValueAsString(body)
//                    .getBytes(StandardCharsets.UTF_8);
//        } catch (Exception e) {
//            return "{\"title\":\"Unauthorized\"}".getBytes(StandardCharsets.UTF_8);
//        }
//    }
//}
