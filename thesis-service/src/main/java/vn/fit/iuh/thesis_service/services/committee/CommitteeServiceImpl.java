package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeMember;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeSession;
import vn.fit.iuh.thesis_service.domain.committee.RoleAssignment;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeStatisticsResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeBasicInfo;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeWithMembersResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeExportDataResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.PeriodStudentResultsResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.StudentResultSummary;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeRegistrationPeriod;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeApprovalRepository;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.services.UserTransformationService;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.committee.CommitteeMapper;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeMemberRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeSessionRepository;
import vn.fit.iuh.thesis_service.services.EstablishmentDecisionHelper;
import vn.fit.iuh.thesis_service.services.registration.CommitteeRegistrationPeriodService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;
import vn.fit.iuh.thesis_service.repositories.committee.ScheduleInfoRepository;
import vn.fit.iuh.thesis_service.domain.committee.ScheduleInfo;
import vn.fit.iuh.thesis_service.dtos.response.committee.InstructorCommitteeSummaryResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.InstructorCommitteeDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeParticipantStatisticsResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeParticipantListResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeParticipantResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.domain.committee.Decision;
import vn.fit.iuh.thesis_service.repositories.committee.DecisionRepository;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.repositories.academic.MajorRepository;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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
    private final CommitteeMemberService committeeMemberService;
    private final CommitteeMapper committeeMapper;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final UserTransformationService transformationService;
    private final CommitteeSessionRepository committeeSessionRepository;
    private final CommitteeRegistrationPeriodService committeeRegistrationPeriodService;
    private final EstablishmentDecisionHelper establishmentDecisionHelper;
    private final CommitteeRegistrationPeriodRepository committeeRegistrationPeriodRepository;
    private final CommitteeApprovalRepository committeeApprovalRepository;
    private final UserContextUtil userContextUtil;
    private final ScheduleInfoRepository scheduleInfoRepository;
    private final MajorRepository majorRepository;
    private final DecisionRepository decisionRepository;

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
            
            Map<String, CommitteeSession> studentSessionMap = new HashMap<>();
            for (String studentId : allStudentIds) {
                List<CommitteeSession> studentSessions = committeeSessionRepository.findByStudentId(studentId);
                for (CommitteeSession session : studentSessions) {
                    if (!studentSessionMap.containsKey(studentId) ||
                        (session.getFinalResult() != null && studentSessionMap.get(studentId).getFinalResult() == null)) {
                        studentSessionMap.put(studentId, session);
                    }
                }
            }
            
            int passedStudents = 0;
            int failedStudents = 0;
            for (CommitteeSession session : studentSessionMap.values()) {
                SessionResult finalResult = session.getFinalResult();
                if (finalResult != null) {
                    if (SessionResult.PASS.equals(finalResult) || SessionResult.CONDITIONAL_PASS.equals(finalResult)) {
                        passedStudents++;
                    } else if (SessionResult.FAIL.equals(finalResult)) {
                        failedStudents++;
                    }
                }
            }
            
            // Get all sessions for total count (not just one per student)
            List<CommitteeSession> allSessions = new ArrayList<>();
            for (String studentId : allStudentIds) {
                allSessions.addAll(committeeSessionRepository.findByStudentId(studentId));
            }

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
        
        LocalDate establishmentDate = establishmentDecisionHelper.getEstablishmentDecisionDate(periodId);
        log.debug("[FIND-BY-PERIOD] Establishment date for period {}: {}", periodId, establishmentDate);
        
        return committees.stream()
                .map(committee -> {
                    CommitteeDetailResponse response = committeeMapper.toDetailResponse(committee);
                    response.setEstablishmentDate(establishmentDate);
                    return response;
                })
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
        log.info("[ADD-MEMBERS] Adding {} members to committee {}", userIds.size(), committeeId);
        committeeMemberService.addMembersInternal(committeeId, userIds);
        log.info("[ADD-MEMBERS] Successfully added members to committee {}", committeeId);
    }

    @Override
    @Transactional
    public void removeMembers(String committeeId, List<String> committeeMemberIds) {
        log.info("[REMOVE-MEMBERS] Removing {} members from committee {}", committeeMemberIds.size(), committeeId);
        committeeMemberService.deleteMembersInternal(committeeId, committeeMemberIds);
        log.info("[REMOVE-MEMBERS] Successfully removed members from committee {}", committeeId);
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

        String periodId = committee.getPeriodId();
        Set<String> approvedStudentIds = new HashSet<>(studentIds);
        
        if (periodId != null) {
            Optional<CommitteeRegistrationPeriod> periodOpt = committeeRegistrationPeriodRepository.findById(periodId);
            if (periodOpt.isPresent()) {
                CommitteeRegistrationPeriod period = periodOpt.get();
                if (period.getType() != null) {
                    List<String> approvedIds = committeeApprovalRepository
                            .findByPeriodIdAndStatusAndApprovalType(periodId, AssignmentStatus.APPROVED, period.getType())
                            .stream()
                            .map(approval -> approval.getStudentId())
                            .filter(java.util.Objects::nonNull)
                            .distinct()
                            .collect(Collectors.toList());
                    
                    // Filter studentIds để chỉ giữ lại những students có approval đúng
                    approvedStudentIds = approvedStudentIds.stream()
                            .filter(approvedIds::contains)
                            .collect(Collectors.toSet());
                    
                    log.info("[GET-COMMITTEE-STUDENTS] Filtered to {} students with correct approvalType for period type {}", 
                            approvedStudentIds.size(), period.getType());
                }
            }
        }

        if (approvedStudentIds.isEmpty()) {
            log.info("[GET-COMMITTEE-STUDENTS] No approved students found after filtering");
            return List.of();
        }

        LocalDate decisionDate = establishmentDecisionHelper.getEstablishmentDecisionDate(periodId);
        log.info("[GET-COMMITTEE-STUDENTS] Using decisionDate: {} for committee {}", decisionDate, committeeId);

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(new ArrayList<>(approvedStudentIds));
        final LocalDate finalDecisionDate = decisionDate;
        
        return registrations.stream()
                .map(registration -> transformationService.buildStudentRegistrationDetailResponse(registration, finalDecisionDate))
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
                .map(committee -> {
                    String periodName = null;
                    if (committee.getPeriodId() != null) {
                        Optional<CommitteeRegistrationPeriod> periodOpt = committeeRegistrationPeriodRepository.findById(committee.getPeriodId());
                        periodName = periodOpt.map(CommitteeRegistrationPeriod::getName).orElse(null);
                    }
                    return CommitteeBasicInfo.builder()
                            .id(committee.getId())
                            .name(committee.getName())
                            .periodId(committee.getPeriodId())
                            .periodName(periodName)
                            .build();
                })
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

    @Override
    public List<CommitteeExportDataResponse> getExportData(String periodId) {
        log.info("[GET-EXPORT-DATA] Getting export data for period: {}", periodId);
        
        List<Committee> committeesInPeriod = committeeRepository.findByPeriodId(periodId);
        log.info("[GET-EXPORT-DATA] Found {} committees in period {}", committeesInPeriod.size(), periodId);
        List<CommitteeExportDataResponse> exportDataList = new ArrayList<>();
        
        for (Committee committee : committeesInPeriod) {
            log.info("[GET-EXPORT-DATA] Processing committee: {} (ID: {})", committee.getName(), committee.getId());
            try {
                List<CommitteeMember> committeeMembers = committeeMemberRepository.findByCommitteeId(committee.getId());
                log.info("[GET-EXPORT-DATA] Found {} members in committee {}", committeeMembers.size(), committee.getId());
                List<CommitteeExportDataResponse.CommitteeMember> committeeMembersWithRoles = new ArrayList<>();
                
                Map<String, String> memberRoleMap = new HashMap<>();
                if (committee.getStudentIds() != null && !committee.getStudentIds().isEmpty()) {
                    log.info("[GET-EXPORT-DATA] Committee {} has {} students", committee.getId(), committee.getStudentIds().size());
                    for (String studentId : committee.getStudentIds()) {
                        List<CommitteeSession> studentSessions = committeeSessionRepository.findByStudentId(studentId);
                        for (CommitteeSession session : studentSessions) {
                            if (session.getRoleAssignments() != null) {
                                for (RoleAssignment roleAssignment : session.getRoleAssignments()) {
                                    memberRoleMap.put(roleAssignment.getCommitteeMemberId(), roleAssignment.getRole().getLabel());
                                }
                            }
                        }
                    }
                }
                
                for (CommitteeMember member : committeeMembers) {
                    try {
                        InstructorInfoResponse instructorInfo = transformationService.getInstructorInfoById(member.getUserId());
                        if (instructorInfo != null) {
                            committeeMembersWithRoles.add(CommitteeExportDataResponse.CommitteeMember.builder()
                                    .committeeMemberId(member.getId())
                                    .fullName(instructorInfo.getFullName())
                                    .degrees(instructorInfo.getDegrees() != null ? instructorInfo.getDegrees() : List.of())
                                    .organization(instructorInfo.getOrganization() != null ? instructorInfo.getOrganization() : "")
                                    .notes(member.getNotes() != null ? member.getNotes() : "")
                                    .build());
                        }
                    } catch (Exception e) {
                        log.error("[GET-EXPORT-DATA] Error processing member: {}, error: {}", member.getId(), e.getMessage(), e);
                    }
                }
                
                Map<String, InstructorInfoResponse> memberInfoMap = new HashMap<>();
                Map<String, CommitteeMember> committeeMemberMap = new HashMap<>();
                for (CommitteeMember member : committeeMembers) {
                    try {
                        InstructorInfoResponse instructorInfo = transformationService.getInstructorInfoById(member.getUserId());
                        if (instructorInfo != null) {
                            memberInfoMap.put(member.getId(), instructorInfo);
                            committeeMemberMap.put(member.getId(), member);
                        }
                    } catch (Exception e) {
                        log.error("[GET-EXPORT-DATA] Error getting instructor info for member: {}, error: {}", member.getId(), e.getMessage(), e);
                    }
                }
                
                List<CommitteeExportDataResponse.StudentSession> students = new ArrayList<>();
                
                if (committee.getStudentIds() != null && !committee.getStudentIds().isEmpty()) {
                    log.info("[GET-EXPORT-DATA] Processing {} students for committee {}", committee.getStudentIds().size(), committee.getId());
                    for (String studentId : committee.getStudentIds()) {
                        log.debug("[GET-EXPORT-DATA] Processing student: {}", studentId);
                        try {
                            List<StudentRegistration> studentRegistrations = studentRegistrationRepository.findByStudentId(studentId);
                            if (studentRegistrations.isEmpty()) {
                                log.warn("[GET-EXPORT-DATA] Student registration not found for studentId: {}", studentId);
                                continue;
                            }
                            
                            StudentRegistration studentRegistration = studentRegistrations.get(0);
                            StudentRegistrationInstructorDetailResponse studentDetailWithInstructors = 
                                transformationService.buildStudentRegistrationResponse(studentRegistration);
                            
                            List<CommitteeExportDataResponse.MemberRole> memberRoles = new ArrayList<>();
                            Optional<CommitteeSession> committeeSessionOpt = committeeSessionRepository.findByCommitteeIdAndStudentId(committee.getId(), studentId);
                            if (committeeSessionOpt.isPresent()) {
                                CommitteeSession committeeSession = committeeSessionOpt.get();
                                log.debug("[GET-EXPORT-DATA] Found committee session for student {} in committee {}", studentId, committee.getId());
                                if (committeeSession.getRoleAssignments() != null) {
                                    log.debug("[GET-EXPORT-DATA] Found {} role assignments for student {}", committeeSession.getRoleAssignments().size(), studentId);
                                    for (RoleAssignment roleAssignment : committeeSession.getRoleAssignments()) {
                                        InstructorInfoResponse instructorInfo = memberInfoMap.get(roleAssignment.getCommitteeMemberId());
                                        CommitteeMember member = committeeMemberMap.get(roleAssignment.getCommitteeMemberId());
                                        if (instructorInfo != null && member != null) {
                                            log.debug("[GET-EXPORT-DATA] Adding member role: {} - {} ({})", 
                                                instructorInfo.getFullName(), roleAssignment.getRole().getLabel(), roleAssignment.getCommitteeMemberId());
                                            memberRoles.add(CommitteeExportDataResponse.MemberRole.builder()
                                                    .committeeMemberId(roleAssignment.getCommitteeMemberId())
                                                    .fullName(instructorInfo.getFullName())
                                                    .role(roleAssignment.getRole().getLabel())
                                                    .degrees(instructorInfo.getDegrees() != null ? instructorInfo.getDegrees() : List.of())
                                                    .build());
                                        } else {
                                            log.warn("[GET-EXPORT-DATA] Missing instructor info or member for committeeMemberId: {}", roleAssignment.getCommitteeMemberId());
                                        }
                                    }
                                }
                            } else {
                                log.warn("[GET-EXPORT-DATA] No committee session found for student {} in committee {}", studentId, committee.getId());
                            }
                        
                            log.debug("[GET-EXPORT-DATA] Created {} member roles for student {}", memberRoles.size(), studentId);
                            students.add(CommitteeExportDataResponse.StudentSession.builder()
                                    .personCode(studentDetailWithInstructors.getStudent().getPersonCode())
                                    .fullName(studentDetailWithInstructors.getStudent().getFullName())
                                    .classGroup(studentDetailWithInstructors.getStudent().getClassGroup())
                                    .topicTitle(studentDetailWithInstructors.getTopic() != null ? 
                                        studentDetailWithInstructors.getTopic().getTitle() : "")
                                    .topicTitleEn(studentDetailWithInstructors.getTopic() != null ? 
                                        studentDetailWithInstructors.getTopic().getTitleEn() : "")
                                    .instructors(studentDetailWithInstructors.getInstructorDetailAssignments().stream()
                                            .<CommitteeExportDataResponse.Instructor>map(instructorAssignment -> CommitteeExportDataResponse.Instructor.builder()
                                                    .fullName(instructorAssignment.getInstructor().getFullName())
                                                    .degrees(instructorAssignment.getInstructor().getDegrees() != null 
                                                            ? instructorAssignment.getInstructor().getDegrees() 
                                                            : List.of())
                                                    .guideMode(instructorAssignment.getMode() != null 
                                                            ? instructorAssignment.getMode().toString() 
                                                            : "")
                                                    .build())
                                            .toList())
                                    .notes(committeeSessionOpt.isPresent() && committeeSessionOpt.get().getNotes() != null ? committeeSessionOpt.get().getNotes() : "")
                                    .memberRoles(memberRoles)
                                    .build());
                                    
                            log.debug("[GET-EXPORT-DATA] Successfully processed student: {} with {} member roles", studentId, memberRoles.size());
                        } catch (Exception e) {
                            log.error("[GET-EXPORT-DATA] Error processing student: {}, error: {}", studentId, e.getMessage(), e);
                        }
                    }
                } else {
                    log.info("[GET-EXPORT-DATA] Committee {} has no students", committee.getId());
                }
                
                if (!students.isEmpty()) {
                    log.info("[GET-EXPORT-DATA] Adding committee {} to export data with {} students and {} members", 
                        committee.getName(), students.size(), committeeMembersWithRoles.size());
                    exportDataList.add(CommitteeExportDataResponse.builder()
                            .name(committee.getName())
                            .members(committeeMembersWithRoles)
                            .students(students)
                            .build());
                } else {
                    log.info("[GET-EXPORT-DATA] Skipping committee {} - no students to export", committee.getName());
                }
                
            } catch (Exception e) {
                log.error("[GET-EXPORT-DATA] Error processing committee: {}, error: {}", committee.getId(), e.getMessage(), e);
            }
        }
        
        log.info("[GET-EXPORT-DATA] Generated {} export records for period {}", exportDataList.size(), periodId);
        log.info("[GET-EXPORT-DATA] Export data summary: {} committees processed", committeesInPeriod.size());
        return exportDataList;
    }
    
    @Override
    @Transactional(readOnly = true)
    public PeriodStudentResultsResponse getStudentResultsForPeriod(String periodId) {
        log.info("[GET-STUDENT-RESULTS] Getting student results for period: {}", periodId);
        
        try {
            Optional<CommitteeRegistrationPeriod> periodOpt = committeeRegistrationPeriodRepository.findById(periodId);
            if (periodOpt.isEmpty()) {
                log.warn("[GET-STUDENT-RESULTS] Period not found: {}", periodId);
                return PeriodStudentResultsResponse.builder()
                        .periodId(periodId)
                        .totalStudents(0)
                        .passedCount(0)
                        .failedCount(0)
                        .pendingCount(0)
                        .passedStudents(List.of())
                        .failedStudents(List.of())
                        .pendingStudents(List.of())
                        .build();
            }
            
            CommitteeRegistrationPeriod period = periodOpt.get();
            List<Committee> committees = committeeRepository.findByPeriodId(periodId);
            
            // Get all student IDs from all committees in the period
            Set<String> allStudentIds = new HashSet<>();
            for (Committee committee : committees) {
                if (committee.getStudentIds() != null && !committee.getStudentIds().isEmpty()) {
                    allStudentIds.addAll(committee.getStudentIds());
                }
            }
            
            // Get all sessions for all committees in the period
            Map<String, CommitteeSession> studentSessionMap = new HashMap<>();
            for (Committee committee : committees) {
                List<CommitteeSession> committeeSessions = committeeSessionRepository.findByCommitteeId(committee.getId());
                for (CommitteeSession session : committeeSessions) {
                    String studentId = session.getStudentId();
                    if (!studentSessionMap.containsKey(studentId) || 
                        (session.getFinalResult() != null && studentSessionMap.get(studentId).getFinalResult() == null)) {
                        studentSessionMap.put(studentId, session);
                    }
                }
            }
            
            List<StudentResultSummary> passedStudents = new ArrayList<>();
            List<StudentResultSummary> failedStudents = new ArrayList<>();
            List<StudentResultSummary> pendingStudents = new ArrayList<>();
            
            for (String studentId : allStudentIds) {
                try {
                    CommitteeSession session = studentSessionMap.get(studentId);
                    
                    List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
                    StudentRegistration registration = registrations.isEmpty() ? null : registrations.get(0);
                    
                    StudentRegistrationInstructorDetailResponse studentDetail = null;
                    if (registration != null) {
                        studentDetail = transformationService.buildStudentRegistrationResponse(registration);
                    }
                    
                    Committee studentCommittee = null;
                    for (Committee committee : committees) {
                        if (committee.getStudentIds() != null && committee.getStudentIds().contains(studentId)) {
                            studentCommittee = committee;
                            break;
                        }
                    }
                    
                    List<StudentResultSummary.InstructorInfo> instructorInfoList = new ArrayList<>();
                    if (studentDetail != null && studentDetail.getInstructorDetailAssignments() != null) {
                        for (var instructorAssignment : studentDetail.getInstructorDetailAssignments()) {
                            if (instructorAssignment.getInstructor() != null) {
                                StudentResultSummary.InstructorInfo instructorInfo = StudentResultSummary.InstructorInfo.builder()
                                        .fullName(instructorAssignment.getInstructor().getFullName())
                                        .degrees(instructorAssignment.getInstructor().getDegrees())
                                        .mode(instructorAssignment.getMode() != null ? instructorAssignment.getMode().name() : null)
                                        .build();
                                instructorInfoList.add(instructorInfo);
                            }
                        }
                    }
                    
                    StudentResultSummary summary = StudentResultSummary.builder()
                            .studentId(studentId)
                            .personCode(studentDetail != null && studentDetail.getStudent() != null ? 
                                    studentDetail.getStudent().getPersonCode() : studentId)
                            .fullName(studentDetail != null && studentDetail.getStudent() != null ? 
                                    studentDetail.getStudent().getFullName() : "Unknown")
                            .classGroup(studentDetail != null && studentDetail.getStudent() != null ? 
                                    studentDetail.getStudent().getClassGroup() : "")
                            .topicTitle(studentDetail != null && studentDetail.getTopic() != null ? 
                                    studentDetail.getTopic().getTitle() : "")
                            .topicTitleEn(studentDetail != null && studentDetail.getTopic() != null ? 
                                    studentDetail.getTopic().getTitleEn() : "")
                            .committeeId(studentCommittee != null ? studentCommittee.getId() : "")
                            .committeeName(studentCommittee != null ? studentCommittee.getName() : "")
                            .instructors(instructorInfoList)
                            .build();
                    
                    if (session != null) {
                        SessionResult finalResult = session.getFinalResult();
                        summary.setResult(finalResult);
                        summary.setFinalScore(session.getFinalScore());
                        
                        // Categorize based on finalResult - same logic as frontend table
                        if (finalResult != null) {
                            if (SessionResult.PASS.equals(finalResult) || SessionResult.CONDITIONAL_PASS.equals(finalResult)) {
                                passedStudents.add(summary);
                            } else if (SessionResult.FAIL.equals(finalResult)) {
                                failedStudents.add(summary);
                            } else {
                                pendingStudents.add(summary);
                            }
                        } else {
                            pendingStudents.add(summary);
                        }
                    } else {
                        pendingStudents.add(summary);
                    }
                    
                } catch (Exception e) {
                    log.error("[GET-STUDENT-RESULTS] Error processing student {}: {}", studentId, e.getMessage());
                }
            }
            
            PeriodStudentResultsResponse response = PeriodStudentResultsResponse.builder()
                    .periodId(periodId)
                    .periodName(period.getName())
                    .totalStudents(allStudentIds.size())
                    .passedCount(passedStudents.size())
                    .failedCount(failedStudents.size())
                    .pendingCount(pendingStudents.size())
                    .passedStudents(passedStudents)
                    .failedStudents(failedStudents)
                    .pendingStudents(pendingStudents)
                    .build();
            
            log.info("[GET-STUDENT-RESULTS] Found {} passed, {} failed, {} pending students", 
                    passedStudents.size(), failedStudents.size(), pendingStudents.size());
            
            return response;
            
        } catch (Exception e) {
            log.error("[GET-STUDENT-RESULTS] Error getting student results: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get student results", e);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<InstructorCommitteeSummaryResponse> getMyCommittees() {
        String userId = userContextUtil.getCurrentUserId();
        if (userId == null) {
            log.warn("[GET-MY-COMMITTEES] No current user found");
            return List.of();
        }
        
        log.info("[GET-MY-COMMITTEES] Getting committees for user {}", userId);
        
        List<CommitteeMember> committeeMembers = committeeMemberRepository.findByUserId(userId);
        if (committeeMembers.isEmpty()) {
            log.info("[GET-MY-COMMITTEES] No committees found for user {}", userId);
            return List.of();
        }
        
        List<String> committeeIds = committeeMembers.stream()
                .map(CommitteeMember::getCommitteeId)
                .distinct()
                .toList();
        
        List<Committee> committees = committeeRepository.findAllById(committeeIds);
        Map<String, CommitteeMember> memberMap = committeeMembers.stream()
                .collect(Collectors.toMap(CommitteeMember::getCommitteeId, m -> m, (m1, m2) -> m1));
        
        List<InstructorCommitteeSummaryResponse> responses = new ArrayList<>();
        
        for (Committee committee : committees) {
            CommitteeMember member = memberMap.get(committee.getId());
            if (member == null) continue;
            
            List<CommitteeSession> sessions = committeeSessionRepository.findByCommitteeId(committee.getId());
            Set<CommitteeRole> instructorRoles = new HashSet<>();
            Set<String> uniqueStudentIds = new HashSet<>();
            
            String committeeMemberId = member.getId();
            
            for (CommitteeSession session : sessions) {
                if (session.getRoleAssignments() != null) {
                    for (RoleAssignment assignment : session.getRoleAssignments()) {
                        if (assignment.getCommitteeMemberId().equals(committeeMemberId)) {
                            instructorRoles.add(assignment.getRole());
                            uniqueStudentIds.add(session.getStudentId());
                        }
                    }
                }
            }
            
            CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(committee.getPeriodId())
                    .orElse(null);
            
            List<ScheduleInfo> scheduleInfos = scheduleInfoRepository.findByCommitteeId(committee.getId());
            LocalDate scheduleDate = null;
            if (!scheduleInfos.isEmpty()) {
                scheduleDate = scheduleInfos.get(0).getScheduledDate();
            }
            
            InstructorCommitteeSummaryResponse response = InstructorCommitteeSummaryResponse.builder()
                    .id(committee.getId())
                    .name(committee.getName())
                    .periodId(committee.getPeriodId())
                    .periodName(period != null ? period.getName() : null)
                    .committeeType(period != null ? period.getType() : null)
                    .status(committee.getStatus())
                    .note(committee.getNote())
                    .roles(instructorRoles.stream().map(Enum::name).collect(Collectors.toList()))
                    .studentCount(uniqueStudentIds.size())
                    .scheduleDate(scheduleDate)
                    .build();
            
            responses.add(response);
        }
        
        log.info("[GET-MY-COMMITTEES] Found {} committees for user {}", responses.size(), userId);
        return responses;
    }
    
    @Override
    @Transactional(readOnly = true)
    public InstructorCommitteeDetailResponse getMyCommitteeDetail(String committeeId, String memberId) {
        String userId = memberId != null ? memberId : userContextUtil.getCurrentUserId();
        if (userId == null) {
            log.warn("[GET-MY-COMMITTEE-DETAIL] No current user found");
            throw new ResourceNotFoundException("User", "id", "current user");
        }
        
        log.info("[GET-MY-COMMITTEE-DETAIL] Getting committee detail for user {}, committeeId={}, memberId={}", userId, committeeId, memberId);
        
        List<CommitteeMember> members = committeeMemberRepository.findByUserId(userId);
        CommitteeMember member = members.stream()
                .filter(m -> m.getCommitteeId().equals(committeeId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeMember", "userId and committeeId", userId + " and " + committeeId));
        
        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));
        
        LocalDate decisionDate = establishmentDecisionHelper.getEstablishmentDecisionDate(committee.getPeriodId());
        log.info("[GET-MY-COMMITTEE-DETAIL] Using decisionDate: {} for committee {}", decisionDate, committeeId);
        
        List<CommitteeSession> sessions = committeeSessionRepository.findByCommitteeId(committeeId);
        List<InstructorCommitteeDetailResponse.StudentAssignmentInfo> studentAssignments = new ArrayList<>();
        
        String committeeMemberId = member.getId();
        Map<String, InstructorCommitteeDetailResponse.StudentAssignmentInfo> studentMap = new HashMap<>();
        final LocalDate finalDecisionDate = decisionDate;
        
        List<CommitteeMember> allCommitteeMembers = committeeMemberRepository.findByCommitteeId(committeeId);
        log.info("[GET-MY-COMMITTEE-DETAIL] Found {} committee members for committeeId={}", allCommitteeMembers.size(), committeeId);
        
        Map<String, InstructorInfoResponse> memberInfoMap = new HashMap<>();
        for (CommitteeMember cm : allCommitteeMembers) {
            try {
                InstructorInfoResponse instructorInfo = finalDecisionDate != null
                        ? transformationService.getInstructorInfoByIdWithSnapshot(cm.getUserId(), finalDecisionDate)
                        : transformationService.getInstructorInfoById(cm.getUserId());
                if (instructorInfo != null) {
                    memberInfoMap.put(cm.getId(), instructorInfo);
                }
            } catch (Exception e) {
                log.error("[GET-MY-COMMITTEE-DETAIL] Error fetching member info for userId={}: {}", cm.getUserId(), e.getMessage());
            }
        }
        
        Set<String> studentIds = new HashSet<>();
        for (CommitteeSession session : sessions) {
            if (session.getRoleAssignments() != null) {
                for (RoleAssignment assignment : session.getRoleAssignments()) {
                    if (assignment.getCommitteeMemberId().equals(committeeMemberId)) {
                        studentIds.add(session.getStudentId());
                    }
                }
            }
        }
        
        log.info("[GET-MY-COMMITTEE-DETAIL] Found {} unique students assigned to instructor", studentIds.size());
        
        if (studentIds.isEmpty()) {
            log.warn("[GET-MY-COMMITTEE-DETAIL] No students found for instructor in committee {}", committeeId);
            return InstructorCommitteeDetailResponse.builder()
                    .id(committee.getId())
                    .name(committee.getName())
                    .periodId(committee.getPeriodId())
                    .periodName(null)
                    .committeeType(null)
                    .status(committee.getStatus())
                    .note(committee.getNote())
                    .studentAssignments(List.of())
                    .build();
        }
        
        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(new ArrayList<>(studentIds));
        log.info("[GET-MY-COMMITTEE-DETAIL] Found {} registrations for {} students", registrations.size(), studentIds.size());
        
        Map<String, StudentRegistrationDetailResponse> studentDetailMap = new HashMap<>();
        for (StudentRegistration registration : registrations) {
            try {
                StudentRegistrationDetailResponse studentDetail = transformationService.buildStudentRegistrationDetailResponse(registration, finalDecisionDate);
                if (studentDetail != null) {
                    studentDetailMap.put(registration.getStudentId(), studentDetail);
                    log.debug("[GET-MY-COMMITTEE-DETAIL] Successfully built detail for studentId={}, topicTitle={}, instructorsCount={}", 
                            registration.getStudentId(), studentDetail.getTopicTitle(), 
                            studentDetail.getInstructors() != null ? studentDetail.getInstructors().size() : 0);
                } else {
                    log.warn("[GET-MY-COMMITTEE-DETAIL] Failed to build student detail for studentId={}", registration.getStudentId());
                }
            } catch (Exception e) {
                log.error("[GET-MY-COMMITTEE-DETAIL] Error building student detail for studentId={}: {}", registration.getStudentId(), e.getMessage(), e);
            }
        }
        
        for (CommitteeSession session : sessions) {
            if (session.getRoleAssignments() != null) {
                boolean hasCurrentInstructor = session.getRoleAssignments().stream()
                        .anyMatch(ra -> ra.getCommitteeMemberId().equals(committeeMemberId));
                
                if (hasCurrentInstructor) {
                    String studentId = session.getStudentId();
                    
                    if (!studentMap.containsKey(studentId)) {
                        StudentRegistrationDetailResponse studentDetail = studentDetailMap.get(studentId);
                        
                        if (studentDetail == null) {
                            log.warn("[GET-MY-COMMITTEE-DETAIL] No student detail found for studentId={}", studentId);
                            continue;
                        }
                        
                        ScheduleInfo scheduleInfo = null;
                        if (session.getScheduleInfoId() != null) {
                            try {
                                scheduleInfo = scheduleInfoRepository.findById(session.getScheduleInfoId())
                                        .orElse(null);
                            } catch (Exception e) {
                                log.error("[GET-MY-COMMITTEE-DETAIL] Error fetching schedule info for scheduleInfoId={}: {}", session.getScheduleInfoId(), e.getMessage(), e);
                            }
                        }
                        
                        RoleAssignment currentInstructorAssignment = session.getRoleAssignments().stream()
                                .filter(ra -> ra.getCommitteeMemberId().equals(committeeMemberId))
                                .findFirst()
                                .orElse(null);
                        
                        List<InstructorCommitteeDetailResponse.CommitteeMemberRoleInfo> committeeMembers = new ArrayList<>();
                        for (RoleAssignment roleAssignment : session.getRoleAssignments()) {
                            InstructorInfoResponse memberInfo = memberInfoMap.get(roleAssignment.getCommitteeMemberId());
                            if (memberInfo != null) {
                                InstructorCommitteeDetailResponse.CommitteeMemberRoleInfo memberRoleInfo = 
                                        InstructorCommitteeDetailResponse.CommitteeMemberRoleInfo.builder()
                                        .memberName(memberInfo.getFullName())
                                        .degrees(memberInfo.getDegrees())
                                        .role(roleAssignment.getRole())
                                        .build();
                                committeeMembers.add(memberRoleInfo);
                            }
                        }
                        
                        InstructorCommitteeDetailResponse.StudentAssignmentInfo assignmentInfo = 
                                InstructorCommitteeDetailResponse.StudentAssignmentInfo.builder()
                                .studentId(studentId)
                                .studentName(studentDetail.getFullName())
                                .personCode(studentDetail.getPersonCode())
                                .dateOfBirth(studentDetail.getDateOfBirth())
                                .gender(studentDetail.getGender())
                                .classGroup(studentDetail.getClassGroup())
                                .topicTitle(studentDetail.getTopicTitle())
                                .topicTitleEn(studentDetail.getTopicTitleEn())
                                .instructors(studentDetail.getInstructors())
                                .assignedRole(currentInstructorAssignment != null ? currentInstructorAssignment.getRole() : null)
                                .sessionStatus(session.getStatus())
                                .scheduledDate(scheduleInfo != null ? scheduleInfo.getScheduledDate() : null)
                                .timeSlot(scheduleInfo != null ? scheduleInfo.getTimeSlot() : null)
                                .scheduleInfoId(session.getScheduleInfoId())
                                .committeeMembers(committeeMembers)
                                .build();
                        
                        studentMap.put(studentId, assignmentInfo);
                    }
                }
            }
        }
        
        studentAssignments.addAll(studentMap.values());
        
        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(committee.getPeriodId())
                .orElse(null);
        
        InstructorCommitteeDetailResponse response = InstructorCommitteeDetailResponse.builder()
                .id(committee.getId())
                .name(committee.getName())
                .periodId(committee.getPeriodId())
                .periodName(period != null ? period.getName() : null)
                .committeeType(period != null ? period.getType() : null)
                .status(committee.getStatus())
                .note(committee.getNote())
                .studentAssignments(studentAssignments)
                .build();
        
        log.info("[GET-MY-COMMITTEE-DETAIL] Found {} student assignments for committee {}", studentAssignments.size(), committeeId);
        return response;
    }
    
    @Override
    public CommitteeParticipantStatisticsResponse getParticipantStatistics(
            DegreeLevel degreeLevel,
            CommitteeType committeeType,
            String cohortId,
            LocalDate fromDate,
            LocalDate toDate
    ) {
        log.info("[GET-PARTICIPANT-STATISTICS] degreeLevel={}, committeeType={}, cohortId={}, from={}, to={}",
                degreeLevel, committeeType, cohortId, fromDate, toDate);
        
        // Find all periods matching criteria
        List<CommitteeRegistrationPeriod> periods = committeeRegistrationPeriodRepository
                .findByCohortIdAndType(cohortId, committeeType);
        
        if (periods.isEmpty()) {
            log.warn("[GET-PARTICIPANT-STATISTICS] No periods found for cohort {} and type {}", cohortId, committeeType);
            return CommitteeParticipantStatisticsResponse.builder()
                    .totalParticipants(0)
                    .completedDefense(0)
                    .pendingDefense(0)
                    .lateParticipants(0)
                    .build();
        }
        
        Set<String> allStudentIds = new HashSet<>();
        List<String> allCommitteeIds = new ArrayList<>();
        
        for (CommitteeRegistrationPeriod period : periods) {
            if (period.getStudentIds() != null) {
                allStudentIds.addAll(period.getStudentIds());
            }
            List<Committee> committees = committeeRepository.findByPeriodId(period.getId());
            allCommitteeIds.addAll(committees.stream().map(Committee::getId).collect(Collectors.toList()));
        }
        
        // Get all sessions for these committees
        List<CommitteeSession> allSessions = new ArrayList<>();
        for (String committeeId : allCommitteeIds) {
            allSessions.addAll(committeeSessionRepository.findByCommitteeId(committeeId));
        }
        
        // Filter by date if provided
        if (fromDate != null || toDate != null) {
            allSessions = allSessions.stream()
                    .filter(session -> {
                        if (session.getScheduleInfoId() == null) return false;
                        Optional<ScheduleInfo> scheduleOpt = scheduleInfoRepository.findById(session.getScheduleInfoId());
                        if (scheduleOpt.isEmpty()) return false;
                        LocalDate scheduleDate = scheduleOpt.get().getScheduledDate();
                        if (scheduleDate == null) return false;
                        
                        boolean afterFrom = fromDate == null || !scheduleDate.isBefore(fromDate);
                        boolean beforeTo = toDate == null || !scheduleDate.isAfter(toDate);
                        return afterFrom && beforeTo;
                    })
                    .collect(Collectors.toList());
        }
        
        int totalParticipants = allStudentIds.size();
        int completedDefense = (int) allSessions.stream()
                .filter(s -> s.getStatus() == SessionStatus.COMPLETED)
                .count();
        int pendingDefense = totalParticipants - completedDefense;
        
        // Calculate late participants (simplified logic - students with completed sessions past their deadline)
        int lateParticipants = 0;
        for (CommitteeSession session : allSessions) {
            if (session.getStatus() == SessionStatus.COMPLETED && session.getScheduleInfoId() != null) {
                Optional<ScheduleInfo> scheduleOpt = scheduleInfoRepository.findById(session.getScheduleInfoId());
                if (scheduleOpt.isPresent()) {
                    LocalDate scheduleDate = scheduleOpt.get().getScheduledDate();
                    // Get student registration to check deadline
                    List<StudentRegistration> registrations = studentRegistrationRepository
                            .findByStudentId(session.getStudentId());
                    if (!registrations.isEmpty()) {
                        StudentRegistration registration = registrations.get(0);
                        Map<StageKey, LocalDate> deadlines = registration.getStageDeadlines();
                        if (deadlines != null) {
                            LocalDate deadline = getDeadlineForCommitteeType(deadlines, committeeType);
                            if (deadline != null && scheduleDate != null && scheduleDate.isAfter(deadline)) {
                                lateParticipants++;
                            }
                        }
                    }
                }
            }
        }
        
        CommitteeParticipantStatisticsResponse response = CommitteeParticipantStatisticsResponse.builder()
                .totalParticipants(totalParticipants)
                .completedDefense(completedDefense)
                .pendingDefense(pendingDefense)
                .lateParticipants(lateParticipants)
                .build();
        
        log.info("[GET-PARTICIPANT-STATISTICS] Result: {}", response);
        return response;
    }
    
    @Override
    public CommitteeParticipantListResponse getParticipantList(
            DegreeLevel degreeLevel,
            CommitteeType committeeType,
            String cohortId,
            LocalDate fromDate,
            LocalDate toDate,
            int page,
            int size
    ) {
        log.info("[GET-PARTICIPANT-LIST] degreeLevel={}, committeeType={}, cohortId={}, page={}, size={}",
                degreeLevel, committeeType, cohortId, page, size);
        
        // Find all periods matching criteria
        List<CommitteeRegistrationPeriod> periods = committeeRegistrationPeriodRepository
                .findByCohortIdAndType(cohortId, committeeType);
        
        if (periods.isEmpty()) {
            return CommitteeParticipantListResponse.builder()
                    .items(new ArrayList<>())
                    .totalElements(0)
                    .totalPages(0)
                    .currentPage(page)
                    .pageSize(size)
                    .build();
        }
        
        Set<String> allStudentIds = new HashSet<>();
        List<String> allCommitteeIds = new ArrayList<>();
        Map<String, String> committeePeriodMap = new HashMap<>();
        Map<String, Decision> periodDecisionMap = new HashMap<>();
        
        for (CommitteeRegistrationPeriod period : periods) {
            if (period.getStudentIds() != null) {
                allStudentIds.addAll(period.getStudentIds());
            }
            Decision periodDecision = resolveResultDecisionForPeriod(period.getId());
            if (periodDecision != null) {
                periodDecisionMap.put(period.getId(), periodDecision);
            }
            List<Committee> committees = committeeRepository.findByPeriodId(period.getId());
            for (Committee committee : committees) {
                allCommitteeIds.add(committee.getId());
                committeePeriodMap.put(committee.getId(), period.getId());
            }
        }
        
        List<CommitteeParticipantResponse> participants = new ArrayList<>();
        
        for (String studentId : allStudentIds) {
            try {
                StudentInfoResponse studentInfo = transformationService.getStudentInfoById(studentId);
                if (studentInfo == null) {
                    log.warn("[GET-PARTICIPANT-LIST] Student info not found for {}", studentId);
                    continue;
                }
                
                String studentMajorId = transformationService.getStudentMajorId(studentId);
                String majorDisplay = buildMajorDisplay(studentMajorId);
                
                CommitteeSession session = null;
                ScheduleInfo scheduleInfo = null;
                String sessionCommitteeId = null;
                
                for (String committeeId : allCommitteeIds) {
                    Optional<CommitteeSession> sessionOpt = committeeSessionRepository
                            .findByCommitteeIdAndStudentId(committeeId, studentId);
                    if (sessionOpt.isPresent()) {
                        session = sessionOpt.get();
                        sessionCommitteeId = committeeId;
                        if (session.getScheduleInfoId() != null) {
                            scheduleInfo = scheduleInfoRepository.findById(session.getScheduleInfoId()).orElse(null);
                        }
                        break;
                    }
                }
                
                if (session == null) {
                    continue;
                }
                
                if (fromDate != null || toDate != null) {
                    if (scheduleInfo == null || scheduleInfo.getScheduledDate() == null) {
                        continue;
                    }
                    LocalDate scheduleDate = scheduleInfo.getScheduledDate();
                    boolean afterFrom = fromDate == null || !scheduleDate.isBefore(fromDate);
                    boolean beforeTo = toDate == null || !scheduleDate.isAfter(toDate);
                    if (!afterFrom || !beforeTo) {
                        continue;
                    }
                }
                
                List<StudentRegistration> registrations = studentRegistrationRepository
                        .findByStudentId(studentId);
                StudentRegistration registration = registrations.isEmpty() ? null : registrations.get(0);
                StudentRegistrationDetailResponse registrationDetail = registration != null
                        ? transformationService.buildStudentRegistrationDetailResponse(registration)
                        : null;
                
                Decision recognitionDecision = null;
                if (registration != null && registration.getDecisionId() != null) {
                    recognitionDecision = decisionRepository.findById(registration.getDecisionId())
                            .filter(decision -> decision.getDecisionType() == DecisionType.ASSIGNMENT)
                            .orElse(null);
                }
                
                // Calculate deadline and late status
                LocalDate deadline = null;
                Boolean isLate = false;
                Integer lateDays = null;
                
                if (registration != null && registration.getStageDeadlines() != null) {
                    deadline = getDeadlineForCommitteeType(registration.getStageDeadlines(), committeeType);
                    if (deadline != null && scheduleInfo != null && scheduleInfo.getScheduledDate() != null) {
                        LocalDate scheduleDate = scheduleInfo.getScheduledDate();
                        if (scheduleDate.isAfter(deadline)) {
                            isLate = true;
                            lateDays = (int) java.time.temporal.ChronoUnit.DAYS.between(deadline, scheduleDate);
                        }
                    }
                }
                
                Decision committeeDecision = null;
                if (sessionCommitteeId != null) {
                    String periodId = committeePeriodMap.get(sessionCommitteeId);
                    if (periodId != null) {
                        committeeDecision = periodDecisionMap.get(periodId);
                    }
                }
                
                CommitteeParticipantResponse participant = CommitteeParticipantResponse.builder()
                        .studentId(studentId)
                        .studentName(registrationDetail != null ? registrationDetail.getFullName() : studentInfo.getFullName())
                        .studentCode(registrationDetail != null ? registrationDetail.getPersonCode() : studentInfo.getPersonCode())
                        .majorName(majorDisplay)
                        .topicTitle(registrationDetail != null ? registrationDetail.getTopicTitle() : null)
                        .recognitionDecision(recognitionDecision != null
                                ? recognitionDecision.getDecisionNumber()
                                : null)
                        .recognitionDate(recognitionDecision != null
                                ? recognitionDecision.getDecisionDate()
                                : null)
                        .decisionNumber(committeeDecision != null
                                ? committeeDecision.getDecisionNumber()
                                : null)
                        .decisionDate(committeeDecision != null
                                ? committeeDecision.getDecisionDate()
                                : (scheduleInfo != null ? scheduleInfo.getScheduledDate() : null))
                        .result(session != null && session.getFinalResult() != null 
                                ? session.getFinalResult().name() : "PENDING")
                        .isLate(isLate)
                        .lateDays(lateDays)
                        .deadline(deadline)
                        .build();
                
                participants.add(participant);
            } catch (Exception e) {
                log.warn("[GET-PARTICIPANT-LIST] Error processing student {}: {}", studentId, e.getMessage());
            }
        }
        
        // Manual pagination
        int totalElements = participants.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalElements);
        
        List<CommitteeParticipantResponse> paginatedItems = fromIndex < totalElements 
                ? participants.subList(fromIndex, toIndex)
                : new ArrayList<>();
        
        CommitteeParticipantListResponse response = CommitteeParticipantListResponse.builder()
                .items(paginatedItems)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .currentPage(page)
                .pageSize(size)
                .build();
        
        log.info("[GET-PARTICIPANT-LIST] Returning {} items out of {} total", paginatedItems.size(), totalElements);
        return response;
    }
    
    private Decision resolveResultDecisionForPeriod(String periodId) {
        List<Decision> decisions = decisionRepository.findByPeriodIdAndDecisionType(periodId, DecisionType.RESULT);
        if (decisions.isEmpty()) {
            return null;
        }
        return decisions.get(0);
    }
    
    private LocalDate getDeadlineForCommitteeType(Map<StageKey, LocalDate> deadlines, CommitteeType committeeType) {
        return switch (committeeType) {
            // Chung cho MASTER và DOCTORAL
            case PROPOSAL_APPROVAL -> deadlines.get(StageKey.PROPOSAL_APPROVAL);
            
            // Chỉ cho MASTER
            case DEFENSE -> deadlines.get(StageKey.DEFENSE);
            
            // Chỉ cho DOCTORAL
            case DISSERTATION_COMPONENT_REVIEW -> deadlines.get(StageKey.DISSERTATION_COMPONENT_REVIEW);
            case EVALUATION_AT_DEPARTMENT_LEVEL -> deadlines.get(StageKey.EVALUATION_AT_DEPARTMENT_LEVEL);
            case EXTERNAL_REVIEW -> deadlines.get(StageKey.EXTERNAL_REVIEW);
            case SCHOOL_LEVEL_DEFENSE -> deadlines.get(StageKey.SCHOOL_LEVEL_DEFENSE);
            
            default -> null;
        };
    }

    private String buildMajorDisplay(String majorId) {
        if (majorId == null) {
            return "Chưa cập nhật";
        }
        return majorRepository.findById(majorId)
                .map(major -> {
                    String code = major.getCode() != null ? major.getCode() : "Không có mã";
                    String name = major.getName() != null ? major.getName() : "Chưa cập nhật";
                    return name + "\n(" + code + ")";
                })
                .orElse("Chưa cập nhật");
    }
    
}
