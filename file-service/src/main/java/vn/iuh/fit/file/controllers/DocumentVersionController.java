package vn.iuh.fit.file.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.file.services.DocumentVersionService;

@RestController
@Slf4j
@RequestMapping("/api/v1/document-versions")
@RequiredArgsConstructor
public class DocumentVersionController {
    private final DocumentVersionService documentVersionService;
}
