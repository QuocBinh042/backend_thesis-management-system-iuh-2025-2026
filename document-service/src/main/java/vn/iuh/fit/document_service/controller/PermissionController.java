package vn.iuh.fit.document_service.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.services.PermissionService;

@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
@RestController
@Slf4j
public class PermissionController {
    private final PermissionService permissionService;
}
