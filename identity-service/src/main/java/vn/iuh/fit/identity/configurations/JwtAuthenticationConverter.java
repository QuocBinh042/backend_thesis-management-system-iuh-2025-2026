package vn.iuh.fit.identity.configurations;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.services.UserService;

import java.util.ArrayList;
import java.util.Collection;

@Component
@Slf4j
public class JwtAuthenticationConverter implements Converter<Jwt, Mono<AbstractAuthenticationToken>> {

    @Autowired
    private UserService userService;

    @Override
    public Mono<AbstractAuthenticationToken> convert(Jwt jwt) {
        String sub = jwt.getSubject();
        log.info("JWT claims: {}", jwt.getClaims());
        log.info("Jwt sub: " + sub);

        if (sub == null || sub.isBlank()) {
            log.warn("JWT is missing 'sub' claim.");
            return Mono.error(new IllegalArgumentException("JWT missing subject claim"));
        }

        return userService.getUserById(sub)
                .doOnNext(user -> log.info("User loaded from DB: {}", user.getUsername()))
                .map(user -> {
                    Collection<GrantedAuthority> authorities = new ArrayList<>();

                    if (user.getRoles() != null) {
                        user.getRoles().forEach(role ->
                                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                        );
                    }

                    if (user.getPermissions() != null) {
                        user.getPermissions().forEach(permission ->
                                authorities.add(new SimpleGrantedAuthority(permission.toUpperCase()))
                        );
                    }

                    return new JwtAuthenticationToken(jwt, authorities, sub);
                });
    }
}
