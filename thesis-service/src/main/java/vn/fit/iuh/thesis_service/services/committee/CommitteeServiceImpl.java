package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeMember;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeSession;
import vn.fit.iuh.thesis_service.dtos.request.committee.AddMembersToCommitteeRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeMemberRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateMemberStatusRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeStatisticsResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeBasicInfo;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeWithMembersResponse;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.BulkUpdateAvailableSchedulesResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.ActiveCommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeExportDataResponse;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.services.UserTransformationService;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.committee.CommitteeMapper;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeMemberRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeSessionRepository;
import vn.fit.iuh.thesis_service.services.registration.CommitteeRegistrationPeriodService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeServiceImpl.java
 * @date 8/12/2025 8:06 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeServiceImpl implements CommitteeService {
    private final CommitteeRepository committeeRepository;
    private final CommitteeMemberRepository committeeMemberRepository;
    private final CommitteeMapper committeeMapper;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final UserTransformationService transformationService;
    private final CommitteeSessionRepository committeeSessionRepository;
    private final CommitteeRegistrationPeriodService committeeRegistrationPeriodService;

    @Override
    @Transactional
    public CommitteeResponse create(CommitteeCreateRequest request) {
        log.info("[CREATE-COMMITTEE] Creating committee, period={}",
                request.getPeriodId());

        Committee committee = committeeMapper.toEntity(request);
        Committee saved = committeeRepository.save(committee);

        log.info("[CREATE-COMMITTEE] Successfully created committee, committeeId={}, status={}",
                saved.getId(), saved.getStatus());

        return committeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CommitteeResponse update(String id, CommitteeCreateRequest request) {
        log.info("[UPDATE-COMMITTEE] Updating committee, committeeId={}", id);

        Committee existingCommittee = committeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", id));

        Committee updatedCommittee = committeeMapper.toEntity(request);
        updatedCommittee.setId(existingCommittee.getId());
        updatedCommittee.setCreatedAt(existingCommittee.getCreatedAt());

        Committee saved = committeeRepository.save(updatedCommittee);

        log.info("[UPDATE-COMMITTEE] Successfully updated committee, committeeId={}", id);
        return committeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeleteResponse delete(String id) {
        log.info("[DELETE-COMMITTEE] Deleting committee, committeeId={}", id);

        if (!committeeRepository.existsById(id)) {
            log.error("[DELETE-COMMITTEE] Committee not found, committeeId={}", id);
            return DeleteResponse.builder()
                    .success(false)
                    .canDelete(false)
                    .message("Không tìm thấy hội đồng")
                    .reason("Không tìm thấy hội đồng")
                    .build();
        }

        Committee committeeWithStudents = committeeRepository.findByIdWithStudentIds(id);
        boolean hasStudents = committeeWithStudents != null && 
                             committeeWithStudents.getStudentIds() != null && 
                             !committeeWithStudents.getStudentIds().isEmpty();
        
        if (hasStudents) {
            log.warn("[DELETE-COMMITTEE] Cannot delete committee, students are still assigned, committeeId={}", id);
            return DeleteResponse.builder()
                    .success(false)
                    .canDelete(false)
                    .message("Không thể xóa hội đồng")
                    .reason("Vẫn còn sinh viên được phân công vào hội đồng này")
                    .build();
        }

        committeeRepository.deleteById(id);
        log.info("[DELETE-COMMITTEE] Successfully deleted committee, committeeId={}", id);
        
        return DeleteResponse.builder()
                .success(true)
                .canDelete(true)
                .message("Xóa hội đồng thành công")
                .reason("")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeResponse findById(String id) {
        log.info("[FIND-COMMITTEE-BY-ID] Finding committee, committeeId={}", id);

        Committee committee = committeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[FIND-COMMITTEE-BY-ID] Committee not found, committeeId={}", id);
                    return new ResourceNotFoundException("Committee", "id", id);
                });

        log.info("[FIND-COMMITTEE-BY-ID] Successfully found committee, committeeId={}, name={}", id, committee.getName());
        return committeeMapper.toResponse(committee);
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeStatisticsResponse getStatistics(String period) {
        log.info("[COMMITTEE-STATISTICS] Getting statistics for period={}", period);

        try {
            List<Committee> committees = committeeRepository.findByPeriodId(period);

            int totalCommittees = committees.size();

            int activeCommittees = (int) committees.stream()
                    .filter(c -> CommitteeStatus.ACTIVE.equals(c.getStatus()))
                    .count();

            int completedCommittees = (int) committees.stream()
                    .filter(c -> CommitteeStatus.COMPLETED.equals(c.getStatus()))
                    .count();

            int totalStudents = 0;
            if (period != null) {
                try {
                    totalStudents = committeeRegistrationPeriodService.getStudentIdsById(period).size();
                } catch (Exception e) {
                    log.warn("[COMMITTEE-STATISTICS] Could not get students in period: {}", e.getMessage());
                }
            }

            List<String> allStudentIds = committees.stream()
                    .flatMap(c -> c.getStudentIds().stream())
                    .distinct()
                    .toList();
            
            List<CommitteeSession> allSessions = new ArrayList<>();
            for (String studentId : allStudentIds) {
                allSessions.addAll(committeeSessionRepository.findByStudentId(studentId));
            }
            
            int passedStudents = (int) allSessions.stream()
                    .filter(s -> SessionStatus.COMPLETED.equals(s.getStatus()) && 
                               (SessionResult.PASS.equals(s.getFinalResult()) || SessionResult.CONDITIONAL_PASS.equals(s.getFinalResult())))
                    .count();
            int failedStudents = (int) allSessions.stream()
                    .filter(s -> SessionStatus.COMPLETED.equals(s.getStatus()) && SessionResult.FAIL.equals(s.getFinalResult()))
                    .count();

            int totalSessions = allSessions.size();
            int scheduledSessions = (int) allSessions.stream()
                    .filter(s -> SessionStatus.DRAFT.equals(s.getStatus()) || SessionStatus.SCHEDULED.equals(s.getStatus()))
                    .count();
            int completedSessions = (int) allSessions.stream()
                    .filter(s -> SessionStatus.SCHEDULED.equals(s.getStatus()))
                    .count();

            CommitteeStatisticsResponse response = CommitteeStatisticsResponse.builder()
                    .totalCommittees(totalCommittees)
                    .activeCommittees(activeCommittees)
                    .completedCommittees(completedCommittees)
                    .totalStudents(totalStudents)
                    .passedStudents(passedStudents)
                    .failedStudents(failedStudents)
                    .totalSessions(totalSessions)
                    .scheduledSessions(scheduledSessions)
                    .completedSessions(completedSessions)
                    .build();

            log.info("[COMMITTEE-STATISTICS] Statistics calculated successfully");
            return response;

        } catch (Exception e) {
            log.error("[COMMITTEE-STATISTICS] Failed to calculate statistics, error={}", e.getMessage());
            throw new RuntimeException("Không thể tính toán thống kê hội đồng", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommitteeDetailResponse> findByPeriodId(String periodId) {
        log.info("[FIND-BY-PERIOD] Finding committees by periodId={}", periodId);
        
        List<Committee> committees = committeeRepository.findByPeriodId(periodId);
        
        log.info("[FIND-BY-PERIOD] Found {} committees for periodId={}", committees.size(), periodId);
        return committees.stream()
                .map(committeeMapper::toDetailResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addStudents(String committeeId, List<String> studentIds) {
        log.info("[ADD-STUDENTS] Adding {} students to committee {}", studentIds.size(), committeeId);
        
        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));

        if (committee.getStudentIds() == null) {
            committee.setStudentIds(new ArrayList<>());
        }
        Set<String> merged = new HashSet<>(committee.getStudentIds());
        merged.addAll(studentIds);
        committee.setStudentIds(new java.util.ArrayList<>(merged));
        committeeRepository.save(committee);
        
        log.info("[ADD-STUDENTS] Successfully added {} students to committee {}", studentIds.size(), committeeId);
    }

    @Override
    @Transactional
    public void removeStudents(String committeeId, List<String> studentIds) {
        log.info("[REMOVE-STUDENTS] Removing {} students from committee {}", studentIds.size(), committeeId);
        
        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));

        if (committee.getStudentIds() == null) {
            log.warn("[REMOVE-STUDENTS] Committee {} has no students to remove", committeeId);
            return;
        }
        
        committee.getStudentIds().removeAll(studentIds);
        committeeRepository.save(committee);
        
        log.info("[REMOVE-STUDENTS] Successfully removed {} students from committee {}", studentIds.size(), committeeId);
    }

    @Override
    @Transactional
    public void addMembers(String committeeId, List<String> userIds) {
        log.info("[ADD-MEMBERS] Adding {} members to committee {}",
                userIds.size(), committeeId);
        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));

        if (committee.getMembers() == null) {
            committee.setMembers(new ArrayList<>());
        }
        
        List<String> newCommitteeMemberIds = new ArrayList<>();
        
        for (String userId : userIds) {
            // Tạo CommitteeMember record trước
            CommitteeMember committeeMember = CommitteeMember.builder()
                    .committeeId(committeeId)
                    .userId(userId)
                    .status(MemberStatus.DRAFT)
                    .build();
            CommitteeMember savedMember = committeeMemberRepository.save(committeeMember);
            newCommitteeMemberIds.add(savedMember.getId());
            
            log.info("[ADD-MEMBERS] Created CommitteeMember record, committeeId={}, userId={}, committeeMemberId={}, status=DRAFT", 
                    committeeId, userId, savedMember.getId());
        }
        
        // Lưu CommitteeMember IDs vào Committee.members
        Set<String> merged = new HashSet<>(committee.getMembers());
        merged.addAll(newCommitteeMemberIds);
        committee.setMembers(new ArrayList<>(merged));
        committeeRepository.save(committee);
        
        log.info("[ADD-MEMBERS] Successfully added {} members to committee {}", userIds.size(), committeeId);
    }

    @Override
    @Transactional
    public void removeMembers(String committeeId, List<String> committeeMemberIds) {
        log.info("[REMOVE-MEMBERS] Removing {} members from committee {}", committeeMemberIds.size(), committeeId);
        
        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));

        if (committee.getMembers() == null) {
            log.warn("[REMOVE-MEMBERS] Committee {} has no members to remove", committeeId);
            return;
        }
        
        // Xóa CommitteeMember IDs khỏi Committee.members
        committee.getMembers().removeAll(committeeMemberIds);
        committeeRepository.save(committee);

        // Xóa CommitteeMember records
        for (String committeeMemberId : committeeMemberIds) {
            committeeMemberRepository.findById(committeeMemberId)
                    .ifPresent(committeeMember -> {
                        committeeMemberRepository.delete(committeeMember);
                        log.info("[REMOVE-MEMBERS] Deleted CommitteeMember record, committeeId={}, committeeMemberId={}, userId={}", 
                                committeeId, committeeMemberId, committeeMember.getUserId());
                    });
        }
        
        log.info("[REMOVE-MEMBERS] Successfully removed {} members from committee {}", committeeMemberIds.size(), committeeId);
    }


    @Override
    @Transactional(readOnly = true)
    public List<StudentRegistrationDetailResponse> getStudentDetails(String committeeId) {
        log.info("[GET-COMMITTEE-STUDENTS] Getting student details for committee {}", committeeId);

        Committee committee = findCommitteeByIdInternal(committeeId);
        List<String> studentIds = committee.getStudentIds();
        if (studentIds == null || studentIds.isEmpty()) {
            return List.of();
        }

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentIds);
        return registrations.stream()
                .map(transformationService::buildStudentRegistrationDetailResponse)
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommitteeBasicInfo> getCommitteesByMemberId(String userId) {
        log.info("[GET-COMMITTEES-BY-MEMBER] Getting committees for user {}", userId);
        
        List<CommitteeMember> committeeMembers = committeeMemberRepository.findByUserId(userId);
        List<String> committeeIds = committeeMembers.stream()
                .map(CommitteeMember::getCommitteeId)
                .toList();
        
        List<Committee> committees = committeeRepository.findAllById(committeeIds);
        return committees.stream()
                .map(committee -> CommitteeBasicInfo.builder()
                        .id(committee.getId())
                        .name(committee.getName())
                        .periodId(committee.getPeriodId())
                        .build())
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CommitteeWithMembersResponse> getAllCommitteesWithMembersByPeriod(String periodId) {
        log.info("[GET-ALL-COMMITTEES-WITH-MEMBERS-BY-PERIOD] Getting all committees with members for period {}", periodId);
        
        List<Committee> committees = committeeRepository.findByPeriodId(periodId);
        return committees.stream()
                .map(committee -> {
                    List<CommitteeMember> committeeMembers = committeeMemberRepository.findByCommitteeId(committee.getId());
                    List<String> userIds = committeeMembers.stream()
                            .map(CommitteeMember::getUserId)
                            .toList();
                    
                    return CommitteeWithMembersResponse.builder()
                            .id(committee.getId())
                            .name(committee.getName())
                            .memberIds(userIds)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private Committee findCommitteeByIdInternal(String committeeId) {
        log.debug("[FIND-COMMITTEE-INTERNAL] Finding committee internally, committeeId={}", committeeId);
        return committeeRepository.findById(committeeId)
                .orElseThrow(() -> {
                    log.error("[FIND-COMMITTEE-INTERNAL] Committee not found internally, committeeId={}", committeeId);
                    return new ResourceNotFoundException("Committee", "id", committeeId);
                });
    }

    private void validateMemberNotExists(Committee committee, String userId) {
        boolean memberExists = committeeMemberRepository.findByCommitteeIdAndUserId(committee.getId(), userId).isPresent();
        if (memberExists) {
            log.warn("[VALIDATE-MEMBER] User {} already exists in committee {}", userId, committee.getId());
            throw new ValidationException("User " + userId + " already exists in committee");
        }
        log.debug("[VALIDATE-MEMBER] User {} validation passed for committee {}", userId, committee.getId());
    }


    @Override
    public List<CommitteeExportDataResponse> getExportData(String periodId) {
        log.info("[GET-EXPORT-DATA] Getting export data for period: {}", periodId);
        
        List<Committee> committeesInPeriod = committeeRepository.findByPeriodId(periodId);
        List<CommitteeExportDataResponse> exportDataList = new ArrayList<>();
        
        for (Committee committee : committeesInPeriod) {
            List<String> studentIdsInCommittee = committee.getStudentIds();
            
            if (studentIdsInCommittee == null || studentIdsInCommittee.isEmpty()) {
                log.warn("[GET-EXPORT-DATA] Committee {} has no students", committee.getId());
                continue;
            }
            
            for (String studentId : studentIdsInCommittee) {
                try {
                    List<CommitteeSession> committeeSessionsForStudent = committeeSessionRepository.findByStudentId(studentId);
                    if (committeeSessionsForStudent.isEmpty()) {
                        log.warn("[GET-EXPORT-DATA] No session found for studentId: {}", studentId);
                        continue;
                    }
                    
                    CommitteeSession committeeSessionForStudent = committeeSessionsForStudent.get(0);
                    
                    List<CommitteeExportDataResponse.CommitteeMember> committeeMembersWithRoles = buildCommitteeMembersFromSession(committeeSessionForStudent);
                    
                    List<StudentRegistration> studentRegistrations = studentRegistrationRepository.findByStudentId(studentId);
                    if (studentRegistrations.isEmpty()) {
                        log.warn("[GET-EXPORT-DATA] Student registration not found for studentId: {}", studentId);
                        continue;
                    }
                    StudentRegistration studentRegistration = studentRegistrations.get(0);
                    
                    StudentRegistrationInstructorDetailResponse studentDetailWithInstructors = transformationService.buildStudentRegistrationResponse(studentRegistration);
                    
                    exportDataList.add(CommitteeExportDataResponse.builder()
                            .name(committee.getName())
                            .members(committeeMembersWithRoles)
                            .note(committee.getNote())
                            .topicTitle(studentDetailWithInstructors.getTopic() != null ? studentDetailWithInstructors.getTopic().getTitle() : "")
                            .topicTitleEn(studentDetailWithInstructors.getTopic() != null ? studentDetailWithInstructors.getTopic().getTitleEn() : "")
                            .instructors(studentDetailWithInstructors.getInstructorDetailAssignments().stream()
                                    .map(instructorAssignment -> CommitteeExportDataResponse.Instructor.builder()
                                            .fullName(instructorAssignment.getInstructor().getFullName())
                                            .degrees(instructorAssignment.getInstructor().getDegrees() != null 
                                                    ? instructorAssignment.getInstructor().getDegrees() 
                                                    : List.of())
                                            .build())
                                    .toList())
                            .personCode(studentDetailWithInstructors.getStudent().getPersonCode())
                            .fullName(studentDetailWithInstructors.getStudent().getFullName())
                            .classGroup(studentDetailWithInstructors.getStudent().getClassGroup())
                            .build());
                    
                } catch (Exception e) {
                    log.error("[GET-EXPORT-DATA] Error processing studentId: {}, error: {}", studentId, e.getMessage(), e);
                }
            }
        }
        
        log.info("[GET-EXPORT-DATA] Generated {} export records for period {}", exportDataList.size(), periodId);
        return exportDataList;
    }
    
    private List<CommitteeExportDataResponse.CommitteeMember> buildCommitteeMembersFromSession(CommitteeSession committeeSession) {
        if (committeeSession.getRoleAssignments() == null || committeeSession.getRoleAssignments().isEmpty()) {
            log.warn("[BUILD-COMMITTEE-MEMBERS] No role assignments in session: {}", committeeSession.getId());
            return List.of();
        }
        Map<String, InstructorInfoResponse> instructorInfoCache = new HashMap<>();

        return committeeSession.getRoleAssignments().stream()
                .map(roleAssignment -> {
                    try {
                        String userId = null;
                        CommitteeMember committeeMember = committeeMemberRepository.findById(roleAssignment.getCommitteeMemberId()).orElse(null);
                        if (committeeMember != null) {
                            userId = committeeMember.getUserId();
                        } else {
                            userId = roleAssignment.getCommitteeMemberId();
                            log.warn("[BUILD-COMMITTEE-MEMBERS] Committee member not found by id: {}. Fallback to treat as userId.", roleAssignment.getCommitteeMemberId());
                        }

                        if (userId == null || userId.isBlank()) {
                            log.warn("[BUILD-COMMITTEE-MEMBERS] Missing userId for committeeMemberId={}", roleAssignment.getCommitteeMemberId());
                            return null;
                        }

                        InstructorInfoResponse instructorInfo = instructorInfoCache.computeIfAbsent(userId, k -> transformationService.getInstructorInfoById(k));
                        if (instructorInfo == null) {
                            log.warn("[BUILD-COMMITTEE-MEMBERS] Instructor info not found for userId: {}", userId);
                            return null;
                        }
                        
                        return CommitteeExportDataResponse.CommitteeMember.builder()
                                .fullName(instructorInfo.getFullName())
                                .role(roleAssignment.getRole().getLabel())
                                .degrees(instructorInfo.getDegrees() != null ? instructorInfo.getDegrees() : List.of())
                                .build();
                                
                    } catch (Exception e) {
                        log.error("[BUILD-COMMITTEE-MEMBERS] Error building member for roleAssignment: {}, error: {}", 
                                roleAssignment.getCommitteeMemberId(), e.getMessage());
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .toList();
    }
}
