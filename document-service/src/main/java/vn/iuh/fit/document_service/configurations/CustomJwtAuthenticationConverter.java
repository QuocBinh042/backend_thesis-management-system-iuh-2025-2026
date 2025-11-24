package vn.iuh.fit.document_service.configurations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Chuyển JWT thành Authentication có đầy đủ roles/permissions từ identity-service.
 */
@Slf4j
@RequiredArgsConstructor
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String sub = jwt.getSubject();
        if (sub == null || sub.isBlank())
            return null;

        FetcherUserByIdRequest request = FetcherUserByIdRequest.newBuilder()
                .setId(sub)
                .build();

        FetcherUserByIdResponse response = studentServiceBlockingStub.fetcherUserById(request);
        log.info("Fetched user by ID: {}, roles: {}, permissions: {}",
                sub, response.getRolesList(), response.getPermissionsList());

        Collection<GrantedAuthority> authorities = new ArrayList<>();
        response.getRolesList()
                .forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase())));
        response.getPermissionsList()
                .forEach(perm -> authorities.add(new SimpleGrantedAuthority(perm.toUpperCase())));

        return new JwtAuthenticationToken(jwt, authorities, sub);
    }
}










