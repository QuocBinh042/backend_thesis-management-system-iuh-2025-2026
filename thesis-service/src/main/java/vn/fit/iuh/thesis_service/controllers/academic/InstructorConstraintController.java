package vn.fit.iuh.thesis_service.controllers.academic;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.academic.InstructorConstraintRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.InstructorConstraintResponse;
import vn.fit.iuh.thesis_service.domain.academic.InstructorConstraint;
import vn.fit.iuh.thesis_service.mappers.academic.InstructorConstraintMapper;
import vn.fit.iuh.thesis_service.services.academic.InstructorConstraintService;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorConstraintController.java
 * @date 7/8/2025 8:17 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequestMapping("/api/instructor-constraints")
@RequiredArgsConstructor
public class InstructorConstraintController {
    private final InstructorConstraintService instructorConstraintService;
    private final InstructorConstraintMapper instructorConstraintMapper;

    @PostMapping
    public ResponseEntity<InstructorConstraintResponse> create(@RequestBody InstructorConstraintRequest request) {
        InstructorConstraint entity = instructorConstraintMapper.toEntity(request);
        InstructorConstraint saved = instructorConstraintService.create(entity);
        return ResponseEntity.ok(instructorConstraintMapper.toResponse(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InstructorConstraintResponse> update(@PathVariable String id, @RequestBody InstructorConstraintRequest request) {
        InstructorConstraint entity = instructorConstraintMapper.toEntity(request);
        InstructorConstraint updated = instructorConstraintService.update(id, entity);
        return ResponseEntity.ok(instructorConstraintMapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        instructorConstraintService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<InstructorConstraintResponse> getById(@PathVariable String id) {
        InstructorConstraint entity = instructorConstraintService.findById(id);
        return ResponseEntity.ok(instructorConstraintMapper.toResponse(entity));
    }

    @GetMapping
    public ResponseEntity<List<InstructorConstraintResponse>> getAll() {
        List<InstructorConstraint> list = instructorConstraintService.findAll();
        return ResponseEntity.ok(list.stream().map(instructorConstraintMapper::toResponse).collect(Collectors.toList()));
    }
}
