package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.SupervisorAssignment;
import vn.fit.iuh.thesis_service.domain.value.AssignmentHistory;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentInfoResponse;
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
import vn.iuh.grpc.GetUserByIdRequest;
import vn.iuh.grpc.GetUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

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
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClientStudentServiceBlockingStub;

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
    public List<SupervisorAssignmentInfoResponse> findByStudentId(String studentId) {
        List<SupervisorAssignment> assignments = supervisorAssignmentRepository.findByStudentId(studentId);
        if (assignments.isEmpty()) {
            log.info("No supervisor assignments found for student: {}", studentId);
        }
        return assignments.stream().map(assignment -> {
            SupervisorAssignmentInfoResponse.InstructorInfo instructorInfo = null;
            try {
                GetUserByIdResponse instructor = userGrpcClientStudentServiceBlockingStub.getUserById(
                        GetUserByIdRequest.newBuilder()
                                .setUserId(assignment.getSupervisorId())
                                .build()
                );
                instructorInfo = SupervisorAssignmentInfoResponse.InstructorInfo.builder()
                        .id(instructor.getId())
                        .personCode(instructor.getUsername())
                        .fullName(instructor.getFullName())
                        .email(instructor.getEmail())
                        .organization(instructor.getOrganization())
                        .position(instructor.getPosition())
                        .degrees(instructor.getDegreesList().stream().toList())
                        .isInternal(instructor.getIsInternal())
                        .facultyName(instructor.getFacultyName())
                        .build();
            } catch (Exception e) {
                log.error("gRPC call failed for supervisorId={}: {}", assignment.getSupervisorId(), e.getMessage());
            }
            return new SupervisorAssignmentInfoResponse(
                    assignment.getId(),
                    assignment.getStudentId(),
                    assignment.getSupervisorId(),
                    null,
                    instructorInfo,
                    assignment.getStatus(),
                    assignment.getMode()
            );
        }).toList();
    }

    @Override
    public List<SupervisorAssignmentInfoResponse> findBySupervisorId(String supervisorId) {
        List<SupervisorAssignment> assignments = supervisorAssignmentRepository.findBySupervisorId(supervisorId);
        if (assignments.isEmpty()) {
            log.info("No supervisor assignments found for supervisor: {}", supervisorId);
        }
        return assignments.stream().map(assignment -> {
            SupervisorAssignmentInfoResponse.StudentInfo studentInfo = null;
            try {
                GetUserByIdResponse student = userGrpcClientStudentServiceBlockingStub.getUserByIdAnyRole(
                        GetUserByIdRequest.newBuilder()
                                .setUserId(assignment.getStudentId())
                                .build()
                );
                studentInfo = SupervisorAssignmentInfoResponse.StudentInfo.builder()
                        .id(student.getId())
                        .personCode(student.getUsername())
                        .fullName(student.getFullName())
                        .email(student.getEmail())
                        .facultyName(student.getFacultyName())
                        .build();
            } catch (Exception e) {
                log.error("gRPC call failed for studentId={}: {}", assignment.getStudentId(), e.getMessage());
            }
            return new SupervisorAssignmentInfoResponse(
                    assignment.getId(),
                    assignment.getStudentId(),
                    assignment.getSupervisorId(),
                    studentInfo,
                    null,
                    assignment.getStatus(),
                    assignment.getMode()
            );
        }).toList();
    }




    @Override
    public List<SupervisorAssignmentResponse> findByStudentIdAndSupervisorId(String studentId, String supervisorId) {
        List<SupervisorAssignment> assignments = supervisorAssignmentRepository.findByStudentIdAndSupervisorId(studentId, supervisorId);
        if (assignments.isEmpty()) {
            log.info("No supervisor assignments found for student: {} and supervisor: {}", studentId, supervisorId);
        }
        return assignments.stream().map(supervisorAssignmentMapper::toResponse).toList();
    }

} 