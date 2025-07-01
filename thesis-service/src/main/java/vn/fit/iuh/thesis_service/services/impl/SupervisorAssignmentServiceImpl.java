package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.SupervisorAssignment;
import vn.fit.iuh.thesis_service.domain.value.AssignmentHistory;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.SupervisorAssignmentMapper;
import vn.fit.iuh.thesis_service.repositories.SupervisorAssignmentRepository;
import vn.fit.iuh.thesis_service.services.SupervisorAssignmentService;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.time.Instant;
import java.util.List;

/**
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
    private final PaginationService paginationService;

    @Override
    public SupervisorAssignmentResponse create(SupervisorAssignmentRequest request) {
        List<SupervisorAssignment> existingAssignments = supervisorAssignmentRepository.findByStudentIdAndSupervisorId(request.getStudentId(), request.getSupervisorId());

        if (!existingAssignments.isEmpty()) {
            throw new DuplicateResourceException("Cặp sinh viên và người hướng dẫn đã tồn tại");
        }

        AssignmentHistory history = new AssignmentHistory();
        history.setAction(ActionType.CREATE);
        history.setActorId(request.getStudentId());
        history.setNote("ĐK mới");
        history.setCreatedAt(Instant.now());

        SupervisorAssignment assignment = new SupervisorAssignment();
        assignment.setRegistrationPeriod(request.getRegistrationPeriod());
        assignment.setStudentId(request.getStudentId());
        assignment.setSupervisorId(request.getSupervisorId());
        assignment.setMode(request.getMode());
        assignment.setStatus(AssignmentStatus.PENDING);
        assignment.setAssignedDate(null);
        assignment.setEndedDate(null);
        assignment.getHistories().add(history);

        SupervisorAssignment saved = supervisorAssignmentRepository.save(assignment);

        return supervisorAssignmentMapper.toResponse(saved);
    }

    @Override
    public SupervisorAssignmentResponse update(String id, SupervisorAssignmentRequest request) {
        log.info("Updating supervisor assignment with id: {}", id);
        
        SupervisorAssignment assignment = supervisorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor assignment", "id", id));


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
    public PaginationResponse<SupervisorAssignmentResponse> findByStudentIdAndSupervisorId(String studentId, String supervisorId, int page, int pageSize) {
        log.info("Finding supervisor assignments for student: {} and supervisor: {} with page: {}, size: {}", studentId, supervisorId, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<SupervisorAssignment> assignments = supervisorAssignmentRepository.findByStudentIdAndSupervisorId(studentId, supervisorId, pageable);
        return paginationService.paginate(assignments.map(supervisorAssignmentMapper::toResponse));
    }

} 