package vn.iuh.fit.file.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.http.codec.multipart.FormFieldPart;
import org.springframework.http.codec.multipart.Part;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.domain.response.FileResponseDto;
import vn.iuh.fit.file.services.FileMgmtService;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileHandler.java
 * @date 5/29/2025 3:31 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Component
@RequiredArgsConstructor
@Slf4j
public class FileHandler {
    private final FileMgmtService fileMgmtService;

    public Mono<ServerResponse> sayHello(ServerRequest request) {
        return ServerResponse.ok().bodyValue("Hello File Service Reactive World IUH Software Development Team!");
    }

    public Mono<ServerResponse> putObject(ServerRequest req) {
        Mono<Jwt> tokenMono = ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .cast(JwtAuthenticationToken.class)
                .map(JwtAuthenticationToken::getToken);

        return tokenMono.flatMap(jwt -> {
            log.info(">>>>>> Current JWT token = {}", jwt.getTokenValue());

            return req.multipartData().flatMap(parts -> {
                List<Part> fileParts = parts.get("file");
                String folder;
                if (parts.containsKey("folder")) {
                    Part folderPart = parts.getFirst("folder");
                    if (folderPart instanceof FormFieldPart) {
                        folder = ((FormFieldPart) folderPart).value();
                    } else {
                        folder = "default-folder";
                    }
                } else {
                    folder = "default-folder";
                }

                if (fileParts == null || fileParts.isEmpty()) {
                    return ServerResponse.badRequest().bodyValue("File part is missing");
                }
                String type;
                if (parts.containsKey("type")) {
                    Part typePart = parts.getFirst("type");
                    if (typePart instanceof FormFieldPart) {
                        type = ((FormFieldPart) typePart).value();
                    } else {
                        type = "default-type";
                    }
                } else {
                    type = "default-type";
                }

                if (fileParts.stream().noneMatch(part -> part instanceof FilePart)) {
                    return ServerResponse.badRequest().bodyValue("Không có file nào được gửi");
                }
                if (fileParts.stream().anyMatch(part ->
                        part instanceof FilePart &&
                                ((FilePart) part).headers().getContentLength() > 5 * 1024 * 1024
                )) {
                    return ServerResponse.status(HttpStatus.PAYLOAD_TOO_LARGE)
                            .bodyValue("File size exceeds the limit of 5MB");
                }

                List<Mono<FileResponseDto>> uploads = fileParts.stream()
                        .filter(part -> part instanceof FilePart)
                        .map(part -> (FilePart) part)
                        .map(file -> fileMgmtService.putObject(file, folder, type))
                        .toList();

                return Flux.merge(uploads)
                        .collectList()
                        .flatMap(results -> ServerResponse.ok().bodyValue(results));
            });
        });
    }


    public Mono<ServerResponse> download(ServerRequest request) {
        Optional<String> optionalPath = request.queryParam("path");

        if (optionalPath.isEmpty()) {
            return ServerResponse.badRequest().bodyValue("Missing 'path' parameter in the request");
        }

        String path = optionalPath.get();
        String filename = path.substring(path.lastIndexOf("/") + 1);

        return fileMgmtService.download(path)
                .flatMap(resource ->
                        ServerResponse.ok()
                                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                                .bodyValue(resource)
                )
                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).bodyValue("File not found"));
    }
}
