package vn.iuh.fit.document_service.services.Impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.mappers.PermissionMapper;
import vn.iuh.fit.document_service.repository.PermissionRepository;
import vn.iuh.fit.document_service.services.PermissionService;

@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionServiceImp implements PermissionService {
    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;
}
