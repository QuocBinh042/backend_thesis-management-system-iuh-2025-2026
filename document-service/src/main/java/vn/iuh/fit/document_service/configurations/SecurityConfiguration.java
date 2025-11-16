package vn.iuh.fit.document_service.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Tạm thời permitAll toàn bộ endpoint của document-service.
 * Khi cần bật phân quyền lại thì sửa phần authorizeHttpRequests bên dưới.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Tắt CSRF vì service dùng stateless API
                .csrf(AbstractHttpConfigurer::disable)
                // Cho phép tất cả request không cần auth
                .authorizeHttpRequests(authz -> authz
                        .anyRequest().permitAll()
                )
                // Không dùng session
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // Tắt form login
                .formLogin(AbstractHttpConfigurer::disable);

        // Không cấu hình oauth2ResourceServer => không bắt buộc JWT
        return http.build();
    }
}


