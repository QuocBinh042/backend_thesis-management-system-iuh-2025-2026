package vn.iuh.fit.document_service.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.services.DocumentVersionService;

@RequestMapping("/api/v1/document-versions")
@RequiredArgsConstructor
@RestController
@Slf4j
public class DocumentVersionController {
    private final DocumentVersionService documentVersionService;
}
