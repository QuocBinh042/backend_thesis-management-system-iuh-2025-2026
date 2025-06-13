package vn.iuh.fit.file.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.http.codec.multipart.FormFieldPart;
import org.springframework.http.codec.multipart.Part;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.domain.FileMgmt;
import vn.iuh.fit.file.domain.request.UploadRequestDto;
import vn.iuh.fit.file.domain.response.FileResponseDto;
import vn.iuh.fit.file.repositories.FileRepository;
import vn.iuh.fit.file.services.FileMgmtService;

import java.util.Collections;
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
        return ServerResponse.ok().bodyValue("Hello File Service Reactive World from IUH Software Development Team!");
    }

    public Mono<ServerResponse> putObject(ServerRequest req) {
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

            List<Mono<FileResponseDto>> uploads = fileParts.stream()
                    .filter(part -> part instanceof FilePart)
                    .map(part -> (FilePart) part)
                    .map(file -> fileMgmtService.putObject(file, folder, type))
                    .toList();

            return Flux.merge(uploads)
                    .collectList()
                    .flatMap(results -> ServerResponse.ok().bodyValue(results));
        });
    }

    public Mono<ServerResponse> download(ServerRequest request) {
        Optional<String> optionalPath = request.queryParam("path");

        if (optionalPath.isEmpty()) {
            return ServerResponse.badRequest().bodyValue("Missing 'path' parameter");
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
