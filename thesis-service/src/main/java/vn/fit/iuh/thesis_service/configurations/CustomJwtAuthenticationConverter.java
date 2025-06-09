package vn.fit.iuh.thesis_service.configurations;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CustomJwtAuthenticationConverter.java
 * @date 6/9/2025 3:27 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = new ArrayList<>();

        List<String> roles = jwt.getClaimAsStringList("roles");
        if (roles != null) {
            roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
        }
        authorities.forEach(auth -> System.out.println("GrantedAuthority: " + auth.getAuthority()));


        String scope = jwt.getClaimAsString("scope");
        if (scope != null && !scope.isBlank()) {
            Arrays.stream(scope.split(" "))
                    .filter(s -> !s.isBlank())
                    .forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission)));
        }
        authorities.forEach(auth -> System.out.println("GrantedAuthority from scope: " + auth.getAuthority()));

        return new JwtAuthenticationToken(jwt, authorities);
    }
}