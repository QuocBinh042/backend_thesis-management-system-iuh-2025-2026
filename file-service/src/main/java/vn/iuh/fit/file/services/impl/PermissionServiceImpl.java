package vn.iuh.fit.file.services.impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.file.mappers.PermissionMapper;
import vn.iuh.fit.file.repositories.PermissionRepository;
import vn.iuh.fit.file.services.PermissionService;

@Slf4j
@RequiredArgsConstructor
@Service
public class PermissionServiceImpl implements PermissionService {
    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;
}
