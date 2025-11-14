package vn.iuh.fit.identity.configurations;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.services.UserService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserDetailCustom implements ReactiveUserDetailsService {
    private final UserService userService;
    private final RoleRepository roleRepository;

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userService.getUserByUsernameReactive(username)
                .switchIfEmpty(Mono.error(new UsernameNotFoundException("User not found")))
                .flatMap(user -> {
                    Set<String> roleNames = user.getRoles();
                    return roleRepository.findAllByNameIn(roleNames)
                            .collectList()
                            .switchIfEmpty(Mono.error(new RuntimeException("Roles not found")))
                            .map(roles -> {
                                List<SimpleGrantedAuthority> authorities = roles.stream()
                                        .flatMap(role -> role.getPermissions().stream())
                                        .distinct()
                                        .map(SimpleGrantedAuthority::new)
                                        .collect(Collectors.toList());

                                return User.withUsername(user.getUsername())
                                        .password(user.getPassword())
                                        .authorities(authorities)
                                        // .disabled(!user.isEnabled())
                                        .build();
                            });
                });
    }
}
