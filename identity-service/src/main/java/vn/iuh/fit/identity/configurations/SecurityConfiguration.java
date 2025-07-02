package vn.iuh.fit.identity.configurations;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.util.Base64;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.util.matcher.PathPatternParserServerWebExchangeMatcher;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.utils.SecurityUtil;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SecurityConfiguration.java
 * @date 6/7/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Configuration
@EnableWebFluxSecurity
@Slf4j
public class SecurityConfiguration {

    @Value("${spring.security.authentication.jwt.base64-secret}")
    private String jwtSecret;
    @Autowired
    private JwtAuthenticationConverter jwtAuthenticationConverter;

    String[] whiteList = {
            "/api/v1/auth/signIn",
            "/api/v1/auth/refresh",
            "/api/v1/auth/introspect",
            "/api/v1/auth/roles-to-permissions",
    };

    @Bean
    public ReactiveAuthenticationManager jwtReactiveAuthenticationManager() {
        return authentication -> {
            if (authentication instanceof JwtAuthenticationToken jwtAuth) {
                return Mono.just(jwtAuth);
            }
            return Mono.error(new IllegalArgumentException("Unsupported authentication token"));
        };
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http,
                                                            CustomAuthenticationEntryPoint customAuthenticationEntryPoint,
                                                            CustomAccessDeniedHandler customAccessDeniedHandler) {
        AuthenticationWebFilter jwtFilter = new AuthenticationWebFilter(jwtReactiveAuthenticationManager());
        jwtFilter.setServerAuthenticationConverter(
                new CookieServerAuthenticationConverter(jwtDecoder(), jwtAuthenticationConverter)
        );
        jwtFilter.setAuthenticationFailureHandler((exchange, ex) ->
                customAuthenticationEntryPoint.commence(exchange.getExchange(), ex)
        );

        http
                .securityMatcher(new PathPatternParserServerWebExchangeMatcher("/api/**"))
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(whiteList).permitAll()
                        .pathMatchers("/api/v1/auth").hasAnyRole("LECTURER_ADVISOR")
                        .pathMatchers("/api/v1/user/**").hasAnyRole("SUPER_ADMIN", "LECTURER_ADVISOR")
                        .anyExchange().authenticated()
                )
                .addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(customAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                )
                .csrf(ServerHttpSecurity.CsrfSpec::disable);

        return http.build();
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE + 1)
    public SecurityWebFilterChain actuatorSecurityFilterChain(ServerHttpSecurity http) {
        http
                .securityMatcher(new PathPatternParserServerWebExchangeMatcher("/actuator/**"))
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange().permitAll()
                )
                .csrf(ServerHttpSecurity.CsrfSpec::disable);

        return http.build();
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(getSecretKey()));
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(getSecretKey())
                .macAlgorithm(SecurityUtil.JWT_ALGORITHM)
                .build();

        return token -> {
            try {
                return Mono.just(decoder.decode(token));
            } catch (Exception e) {
                log.error(">>> JWT decoding error: {}", e.getMessage());
                return Mono.error(e);
            }
        };
    }

    private SecretKey getSecretKey() {
        byte[] keyBytes = Base64.from(jwtSecret).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, SecurityUtil.JWT_ALGORITHM.getName());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

//    @Bean
//    public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
//        return jwt -> {
//            Collection<GrantedAuthority> authorities = new ArrayList<>();
//
//            List<String> roles = jwt.getClaimAsStringList("roles");
//            if (roles != null) {
//                roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
//            }
//
//            String scope = jwt.getClaimAsString("scope");
//            if (scope != null && !scope.isBlank()) {
//                Arrays.stream(scope.split(" "))
//                        .filter(s -> !s.isBlank())
//                        .forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission)));
//            }
//
//            return Mono.just(new JwtAuthenticationToken(jwt, authorities));
//        };
//    }

    @Bean
    @Primary
    public ReactiveAuthenticationManager authenticationManager(ReactiveUserDetailsService userDetailsService) {
        UserDetailsRepositoryReactiveAuthenticationManager manager =
                new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
        manager.setPasswordEncoder(passwordEncoder());
        return manager;
    }


}