package vn.fit.iuh.thesis_service.services.evaluation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;
import vn.fit.iuh.thesis_service.domain.evaluation.StudentResult;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentResultCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentResultUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.StudentResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.evaluation.StudentResultMapper;
import vn.fit.iuh.thesis_service.repositories.evaluation.StudentResultRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentResultServiceImpl.java
 * @date 8/12/2025 10:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentResultServiceImpl implements StudentResultService {

    private final StudentResultRepository studentResultRepository;
    private final StudentResultMapper studentResultMapper;
    private final PaginationService paginationService;

    @Override
    @Transactional
    public StudentResultResponse create(StudentResultCreateRequest request) {
        log.info("[CREATE-STUDENT-RESULT] Creating student result, studentId={}", request.getStudentId());

        if (studentResultRepository.existsByStudentId(request.getStudentId())) {
            log.warn("[CREATE-STUDENT-RESULT] Student result already exists, studentId={}", request.getStudentId());
            throw new DuplicateResourceException("Student result already exists for student: " + request.getStudentId());
        }

        StudentResult studentResult = studentResultMapper.toEntity(request);
        StudentResult saved = studentResultRepository.save(studentResult);

        log.info("[CREATE-STUDENT-RESULT] Successfully created student result, resultId={}, finalScore={}",
                saved.getId(), saved.getFinalScore());

        return studentResultMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public StudentResultResponse update(String id, StudentResultUpdateRequest request) {
        log.info("[UPDATE-STUDENT-RESULT] Updating student result, resultId={}", id);

        StudentResult existingResult = studentResultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("StudentResult", "id", id));

        if (request.getRoleAssignments() != null) {
            existingResult.setRoleAssignments(request.getRoleAssignments());
        }
        if (request.getFinalResult() != null) {
            existingResult.setFinalResult(request.getFinalResult());
        }
        if (request.getFinalScore() != null) {
            existingResult.setFinalScore(request.getFinalScore());
        }
        if (request.getRecommendations() != null) {
            existingResult.setRecommendations(request.getRecommendations());
        }
        if (request.getPresentationSchedule() != null) {
            existingResult.setPresentationSchedule(request.getPresentationSchedule());
        }
        if (request.getCriteriaEvaluationSummary() != null) {
            existingResult.setCriteriaEvaluationSummary(request.getCriteriaEvaluationSummary());
        }

        StudentResult saved = studentResultRepository.save(existingResult);

        log.info("[UPDATE-STUDENT-RESULT] Successfully updated student result, resultId={}", id);
        return studentResultMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE-STUDENT-RESULT] Deleting student result, resultId={}", id);

        if (!studentResultRepository.existsById(id)) {
            throw new ResourceNotFoundException("StudentResult", "id", id);
        }

        studentResultRepository.deleteById(id);
        log.info("[DELETE-STUDENT-RESULT] Successfully deleted student result, resultId={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResultResponse findById(String id) {
        log.info("[FIND-STUDENT-RESULT-BY-ID] Finding student result, resultId={}", id);

        StudentResult studentResult = studentResultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("StudentResult", "id", id));

        return studentResultMapper.toResponse(studentResult);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResultResponse findByStudentId(String studentId) {
        log.info("[FIND-BY-STUDENT-ID] Finding student result, studentId={}", studentId);

        StudentResult studentResult = studentResultRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("StudentResult", "studentId", studentId));

        return studentResultMapper.toResponse(studentResult);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentResultResponse> findAll(int page, int pageSize) {
        log.info("[FIND-ALL-STUDENT-RESULTS] Finding all student results, page={}, pageSize={}", page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<StudentResult> studentResults = studentResultRepository.findAll(pageable);

        return paginationService.paginate(
                studentResults.map(studentResultMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResultResponse> findByFinalResult(String finalResult) {
        log.info("[FIND-BY-FINAL-RESULT] Finding student results by final result, result={}", finalResult);

        SessionResult sessionResult = SessionResult.valueOf(finalResult.toUpperCase());
        List<StudentResult> studentResults = studentResultRepository.findByFinalResult(sessionResult);

        return studentResults.stream()
                .map(studentResultMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResultResponse> findByScoreRange(Double minScore, Double maxScore) {
        log.info("[FIND-BY-SCORE-RANGE] Finding student results by score range, min={}, max={}", minScore, maxScore);

        List<StudentResult> studentResults = studentResultRepository.findByFinalScoreBetween(minScore, maxScore);

        return studentResults.stream()
                .map(studentResultMapper::toResponse)
                .toList();
    }
}
