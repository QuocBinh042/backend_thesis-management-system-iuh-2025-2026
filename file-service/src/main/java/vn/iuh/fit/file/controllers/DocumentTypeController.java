package vn.iuh.fit.file.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.dtos.PaginationResponse;
import vn.iuh.fit.file.dtos.DocumentType.request.DocumentTypeCreateRequest;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeCreateResponse;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeDetailsResponse;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeResponse;
import vn.iuh.fit.file.services.DocumentTypeService;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/document-types")
public class DocumentTypeController {
    private final DocumentTypeService documentTypeService;

}
