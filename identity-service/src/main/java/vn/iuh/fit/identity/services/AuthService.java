package vn.iuh.fit.identity.services;


import org.springframework.security.oauth2.jwt.Jwt;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.request.ReqSignInDTO;
import vn.iuh.fit.identity.domain.response.ResAccountDTO;
import vn.iuh.fit.identity.domain.response.ResRolesToPermissionsDTO;
import vn.iuh.fit.identity.domain.response.ResSignInDTO;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AuthService.java
 * @date 6/4/2025 1:32 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface AuthService {
    Mono<ResSignInDTO> signIn(ReqSignInDTO reqSignInDTO);

    Mono<Jwt> introspect(String token);

    Mono<ResAccountDTO> getAccount(String token);

    Mono<Void> signOut(String jti, String sub, Instant exp);

    Mono<ResSignInDTO> refreshToken(String jti, String sub, Instant exp);

    Mono<ResRolesToPermissionsDTO> getRolesToPermissions();

    Mono<vn.iuh.fit.identity.domain.response.ResChangePasswordDTO> changePassword(String userId, String currentPassword, String newPassword);
}
