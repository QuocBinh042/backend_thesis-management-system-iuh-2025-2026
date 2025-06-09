package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Student;
import vn.fit.iuh.thesis_service.dtos.request.StudentRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.StudentResponse;
import vn.fit.iuh.thesis_service.mappers.StudentMapper;
import vn.fit.iuh.thesis_service.repositories.StudentRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.StudentService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentServiceImpl.java
 * @date 6/8/2025 4:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {
    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;
    private final PaginationService paginationService;

    @Override
    public StudentResponse create(StudentRequest request) {
        Student student = studentMapper.toEntity(request);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    public StudentResponse update(String id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        studentMapper.toEntity(request);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    public void delete(String id) {
        studentRepository.deleteById(id);
    }

    @Override
    public StudentResponse findById(String id) {
        return studentRepository.findById(id)
                .map(studentMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    @Override
    public PaginationResponse<StudentResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<StudentResponse> studentPage = studentRepository.findAll(pageable)
                .map(studentMapper::toResponse);
        return paginationService.paginate(studentPage);
    }

    @Override
    public PaginationResponse<StudentResponse> findByDepartmentId(String departmentId, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<StudentResponse> studentPage = studentRepository.findByDepartmentId(departmentId, pageable)
                .map(studentMapper::toResponse);
        return paginationService.paginate(studentPage);
    }

    @Override
    public PaginationResponse<StudentResponse> findByCohortId(String cohortId, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<StudentResponse> studentPage = studentRepository.findByCohortId(cohortId, pageable)
                .map(studentMapper::toResponse);
        return paginationService.paginate(studentPage);
    }
}
