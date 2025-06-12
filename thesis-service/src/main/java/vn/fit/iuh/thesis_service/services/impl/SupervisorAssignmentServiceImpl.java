package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.SupervisorAssignment;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.SupervisorAssignmentMapper;
import vn.fit.iuh.thesis_service.repositories.SupervisorAssignmentRepository;
import vn.fit.iuh.thesis_service.services.SupervisorAssignmentService;
import vn.fit.iuh.thesis_service.services.StudentService;
import vn.fit.iuh.thesis_service.services.SupervisorService;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.services.PaginationService;

/**
 * Implementation of the SupervisorAssignmentService interface that handles all business logic
 * related to supervisor assignments for thesis students.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentServiceImpl.java
 * @date 6/11/2025 3:08 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupervisorAssignmentServiceImpl implements SupervisorAssignmentService {
    private final SupervisorAssignmentRepository supervisorAssignmentRepository;
    private final SupervisorAssignmentMapper supervisorAssignmentMapper;
    private final StudentService studentService;
    private final SupervisorService supervisorService;
    private final PaginationService paginationService;

    /**
     * Creates a new supervisor assignment after validating the student and supervisor existence
     * and checking for any existing assignments at the same stage.
     *
     * @param request The supervisor assignment request containing student, supervisor and milestone details
     * @return The created supervisor assignment response
     * @throws IllegalArgumentException if assignment already exists or if student/supervisor not found
     */
    @Override
    public SupervisorAssignmentResponse create(SupervisorAssignmentRequest request) {
        log.info("Creating new supervisor assignment for student: {} and supervisor: {}", 
                request.getStudentId(), request.getSupervisorId());
        
        // Validate student and supervisor existence
        validateStudentAndSupervisor(request.getStudentId(), request.getSupervisorId());
        
        // Validate milestone stage key
        validateMilestoneStageKey(request.getMilestoneStageKey());
        
        // Check if assignment already exists for this student and stage
        if (supervisorAssignmentRepository.findByStudentIdAndMilestoneStageKey(
                request.getStudentId(), request.getMilestoneStageKey()) != null) {
            throw new IllegalArgumentException("Assignment already exists for student " + request.getStudentId() 
                    + " at stage " + request.getMilestoneStageKey());
        }

        SupervisorAssignment assignment = supervisorAssignmentMapper.toEntity(request);
        assignment = supervisorAssignmentRepository.save(assignment);
        
        log.info("Successfully created supervisor assignment with id: {}", assignment.getId());
        return supervisorAssignmentMapper.toResponse(assignment);
    }

    /**
     * Updates an existing supervisor assignment after validating all constraints.
     *
     * @param id The ID of the assignment to update
     * @param request The updated assignment details
     * @return The updated supervisor assignment response
     * @throws ResourceNotFoundException if assignment not found
     * @throws IllegalArgumentException if new assignment would conflict with existing one
     */
    @Override
    public SupervisorAssignmentResponse update(String id, SupervisorAssignmentRequest request) {
        log.info("Updating supervisor assignment with id: {}", id);
        
        SupervisorAssignment assignment = supervisorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor assignment", "id", id));

        // Validate student and supervisor existence
        validateStudentAndSupervisor(request.getStudentId(), request.getSupervisorId());
        
        // Validate milestone stage key
        validateMilestoneStageKey(request.getMilestoneStageKey());

        // Check if new assignment would conflict with existing one
        SupervisorAssignment existingAssignment = supervisorAssignmentRepository.findByStudentIdAndMilestoneStageKey(
                request.getStudentId(), request.getMilestoneStageKey());
        if (existingAssignment != null && !existingAssignment.getId().equals(id)) {
            throw new IllegalArgumentException("Assignment already exists for student " + request.getStudentId() 
                    + " at stage " + request.getMilestoneStageKey());
        }

        supervisorAssignmentMapper.updateEntity(assignment, request);
        assignment = supervisorAssignmentRepository.save(assignment);
        
        log.info("Successfully updated supervisor assignment with id: {}", id);
        return supervisorAssignmentMapper.toResponse(assignment);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting supervisor assignment with id: {}", id);
        
        if (!supervisorAssignmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Supervisor assignment", "id", id);
        }
        
        supervisorAssignmentRepository.deleteById(id);
    }

    @Override
    public SupervisorAssignmentResponse findById(String id) {
        log.info("Finding supervisor assignment with id: {}", id);
        
        SupervisorAssignment assignment = supervisorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor assignment", "id", id));
        
        return supervisorAssignmentMapper.toResponse(assignment);
    }

    @Override
    public PaginationResponse<SupervisorAssignmentResponse> findAll(int page, int pageSize) {
        log.info("Finding all supervisor assignments with page: {}, size: {}", page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<SupervisorAssignment> assignments = supervisorAssignmentRepository.findAll(pageable);
        return paginationService.paginate(assignments.map(supervisorAssignmentMapper::toResponse));
    }

    @Override
    public PaginationResponse<SupervisorAssignmentResponse> findByStudentId(String studentId, int page, int pageSize) {
        log.info("Finding supervisor assignments for student: {} with page: {}, size: {}", studentId, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<SupervisorAssignment> assignments = supervisorAssignmentRepository.findByStudentId(studentId, pageable);
        return paginationService.paginate(assignments.map(supervisorAssignmentMapper::toResponse));
    }

    @Override
    public PaginationResponse<SupervisorAssignmentResponse> findBySupervisorId(String supervisorId, int page, int pageSize) {
        log.info("Finding supervisor assignments for supervisor: {} with page: {}, size: {}", supervisorId, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<SupervisorAssignment> assignments = supervisorAssignmentRepository.findBySupervisorId(supervisorId, pageable);
        return paginationService.paginate(assignments.map(supervisorAssignmentMapper::toResponse));
    }

    @Override
    public PaginationResponse<SupervisorAssignmentResponse> findByMilestoneStageKey(StageKey stageKey, int page, int pageSize) {
        log.info("Finding supervisor assignments for milestone stage: {} with page: {}, size: {}", stageKey, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<SupervisorAssignment> assignments = supervisorAssignmentRepository.findByMilestoneStageKey(stageKey, pageable);
        return paginationService.paginate(assignments.map(supervisorAssignmentMapper::toResponse));
    }

    @Override
    public PaginationResponse<SupervisorAssignmentResponse> findByStudentIdAndSupervisorId(String studentId, String supervisorId, int page, int pageSize) {
        log.info("Finding supervisor assignments for student: {} and supervisor: {} with page: {}, size: {}", studentId, supervisorId, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<SupervisorAssignment> assignments = supervisorAssignmentRepository.findByStudentIdAndSupervisorId(studentId, supervisorId, pageable);
        return paginationService.paginate(assignments.map(supervisorAssignmentMapper::toResponse));
    }

    /**
     * Validates that both student and supervisor exist in the system.
     *
     * @param studentId The student ID to validate
     * @param supervisorId The supervisor ID to validate
     * @throws IllegalArgumentException if either student or supervisor not found
     */
    private void validateStudentAndSupervisor(String studentId, String supervisorId) {
        try {
            studentService.findById(studentId);
            supervisorService.findById(supervisorId);
        } catch (ResourceNotFoundException e) {
            throw new IllegalArgumentException("Invalid student or supervisor ID: " + e.getMessage());
        }
    }

    /**
     * Validates that the milestone stage key is valid.
     *
     * @param stageKey The stage key to validate
     * @throws IllegalArgumentException if stage key is invalid
     */
    private void validateMilestoneStageKey(StageKey stageKey) {
        if (stageKey == null) {
            throw new IllegalArgumentException("Milestone stage key cannot be null");
        }
        try {
            StageKey.valueOf(stageKey.name());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid milestone stage key: " + stageKey);
        }
    }
}
