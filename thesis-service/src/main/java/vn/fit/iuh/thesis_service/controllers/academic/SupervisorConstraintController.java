package vn.fit.iuh.thesis_service.controllers.academic;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.academic.SupervisorConstraintRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.SupervisorConstraintResponse;
import vn.fit.iuh.thesis_service.domain.academic.SupervisorConstraint;
import vn.fit.iuh.thesis_service.mappers.academic.SupervisorConstraintMapper;
import vn.fit.iuh.thesis_service.services.academic.SupervisorConstraintService;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorConstraintController.java
 * @date 7/8/2025 8:17 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequestMapping("/api/supervisor-constraints")
@RequiredArgsConstructor
public class SupervisorConstraintController {
    private final SupervisorConstraintService supervisorConstraintService;
    private final SupervisorConstraintMapper supervisorConstraintMapper;

    @PostMapping
    public ResponseEntity<SupervisorConstraintResponse> create(@RequestBody SupervisorConstraintRequest request) {
        SupervisorConstraint entity = supervisorConstraintMapper.toEntity(request);
        SupervisorConstraint saved = supervisorConstraintService.create(entity);
        return ResponseEntity.ok(supervisorConstraintMapper.toResponse(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupervisorConstraintResponse> update(@PathVariable String id, @RequestBody SupervisorConstraintRequest request) {
        SupervisorConstraint entity = supervisorConstraintMapper.toEntity(request);
        SupervisorConstraint updated = supervisorConstraintService.update(id, entity);
        return ResponseEntity.ok(supervisorConstraintMapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        supervisorConstraintService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupervisorConstraintResponse> getById(@PathVariable String id) {
        SupervisorConstraint entity = supervisorConstraintService.findById(id);
        return ResponseEntity.ok(supervisorConstraintMapper.toResponse(entity));
    }

    @GetMapping
    public ResponseEntity<List<SupervisorConstraintResponse>> getAll() {
        List<SupervisorConstraint> list = supervisorConstraintService.findAll();
        return ResponseEntity.ok(list.stream().map(supervisorConstraintMapper::toResponse).collect(Collectors.toList()));
    }
}
