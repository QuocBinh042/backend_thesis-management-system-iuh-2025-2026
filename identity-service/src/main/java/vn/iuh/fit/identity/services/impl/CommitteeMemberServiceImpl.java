package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.constants.Roles;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqUpdateCommitteeMemberDTO;
import vn.iuh.fit.identity.domain.response.ResCommitteeMemberDTO;
import vn.iuh.fit.identity.domain.response.ResGetAllInstructorsDTO;
import vn.iuh.fit.identity.domain.response.ResInstructorByIdDTO;
import vn.iuh.fit.identity.domain.response.ResUserByIdDTO;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.CommitteeMemberService;
import vn.iuh.fit.identity.services.grpc.client.CommitteeGrpcClientService;
import vn.iuh.fit.identity.utils.FacultyContextUtil;
import vn.iuh.fit.identity.utils.NameUtils;
import vn.iuh.grpc.CommitteeWithMembers;
import vn.iuh.grpc.FacultyFindByIdRequest;
import vn.iuh.grpc.FacultyFindByIdResponse;
import vn.iuh.grpc.FacultyServiceGrpc;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeMemberServiceImpl implements CommitteeMemberService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final FacultyContextUtil facultyContextUtil;
    private final CommitteeGrpcClientService committeeGrpcClientService;
    
    @GrpcClient("thesis-service")
    private FacultyServiceGrpc.FacultyServiceBlockingStub facultyServiceStub;
    
    @Override
    public Flux<ResGetAllInstructorsDTO> getCommitteeMembers(String facultyId, String sortBy, Sort.Direction direction, String keyword, String degrees) {
        Flux<User> users;
        Sort sort = Sort.by(Sort.Direction.ASC, "fullName");

        if (keyword != null && !keyword.trim().isEmpty() && degrees != null && !degrees.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            users = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, true, sort)
                    .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()))
                    .filter(user -> {
                        String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                        String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                        boolean matchesKeyword = normalizedFullName.contains(normalizedKeyword) || 
                                               normalizedUsername.contains(normalizedKeyword);
                        boolean matchesDegrees = user.getDegrees() != null && 
                                               user.getDegrees().stream()
                                                       .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase()));
                        return matchesKeyword && matchesDegrees;
                    });
        }
        else if (keyword != null && !keyword.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            users = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, true, sort)
                    .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()))
                    .filter(user -> {
                        String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                        String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                        return normalizedFullName.contains(normalizedKeyword) || 
                               normalizedUsername.contains(normalizedKeyword);
                    });
        }
        else if (degrees != null && !degrees.trim().isEmpty()) {
            users = userRepository.findAllByRolesAndFacultyIdAndIsCommitteeMemberAndDegreesContaining(
                    Roles.LECTURER.toString(), facultyId, true, degrees, sort);
        }
        else {
            users = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, true, sort)
                    .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()));
        }

        return users.flatMapSequential(user -> facultyContextUtil.getFacultyName(user.getFacultyId(), "Unknown Faculty")
                .map(facultyName -> {
                    ResGetAllInstructorsDTO dto = userMapper.toResGetAllInstructorsDTO(user);
                    dto.setFacultyName(facultyName);
                    return dto;
                }))
                .sort((a, b) -> {
                    if ("firstName".equals(sortBy)) {
                        String nameA = NameUtils.extractFirstName(a.getFullName());
                        String nameB = NameUtils.extractFirstName(b.getFullName());
                        return direction == Sort.Direction.ASC ? 
                            nameA.compareToIgnoreCase(nameB) : 
                            nameB.compareToIgnoreCase(nameA);
                    }
                    return direction == Sort.Direction.ASC ? 
                        a.getFullName().compareToIgnoreCase(b.getFullName()) : 
                        b.getFullName().compareToIgnoreCase(a.getFullName());
                });
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getAvailableCommitteeMembersByFaculty(String facultyId, String sortBy, Sort.Direction direction, String keyword, String degrees) {
        log.info("[GET-AVAILABLE-COMMITTEE-MEMBERS-BY-FACULTY] facultyId={}, keyword={}, degrees={}", 
                facultyId, keyword, degrees);

        Flux<User> allLecturers = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, false, Sort.by(Sort.Direction.ASC, "fullName"))
                .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()));

        if (keyword != null && !keyword.trim().isEmpty() && degrees != null && !degrees.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            allLecturers = allLecturers.filter(user -> {
                String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                boolean matchesKeyword = normalizedFullName.contains(normalizedKeyword) || 
                                       normalizedUsername.contains(normalizedKeyword);
                boolean matchesDegrees = user.getDegrees() != null && 
                                       user.getDegrees().stream()
                                               .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase()));
                return matchesKeyword && matchesDegrees;
            });
        }
        else if (keyword != null && !keyword.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            allLecturers = allLecturers.filter(user -> {
                String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                return normalizedFullName.contains(normalizedKeyword) || 
                       normalizedUsername.contains(normalizedKeyword);
            });
        }
        else if (degrees != null && !degrees.trim().isEmpty()) {
            allLecturers = allLecturers.filter(user -> 
                user.getDegrees() != null && 
                user.getDegrees().stream()
                        .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase())));
        }

        return allLecturers.flatMapSequential(user -> facultyContextUtil.getFacultyName(user.getFacultyId(), "Unknown Faculty")
                .map(facultyName -> {
                    ResGetAllInstructorsDTO dto = userMapper.toResGetAllInstructorsDTO(user);
                    dto.setFacultyName(facultyName);
                    return dto;
                }))
                .sort((a, b) -> {
                    if ("firstName".equals(sortBy)) {
                        String nameA = NameUtils.extractFirstName(a.getFullName());
                        String nameB = NameUtils.extractFirstName(b.getFullName());
                        return direction == Sort.Direction.ASC ? 
                            nameA.compareToIgnoreCase(nameB) : 
                            nameB.compareToIgnoreCase(nameA);
                    }
                    return direction == Sort.Direction.ASC ? 
                        a.getFullName().compareToIgnoreCase(b.getFullName()) : 
                        b.getFullName().compareToIgnoreCase(a.getFullName());
                });
    }

    @Override
    public Flux<ResCommitteeMemberDTO> getAvailableCommitteeMembers(String facultyId, String committeeId, String sortBy, Sort.Direction direction, String keyword, String degrees) {
        log.info("[GET-AVAILABLE-COMMITTEE-MEMBERS] facultyId={}, committeeId={}, keyword={}, degrees={}", 
                facultyId, committeeId, keyword, degrees);

        Flux<User> allCommitteeMembers = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, true, Sort.by(Sort.Direction.ASC, "fullName"))
                .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()));

        return committeeGrpcClientService.getCommitteeMembers(committeeId)
                .map(response -> new HashSet<>(response.getMemberIdsList()))
                .onErrorReturn(new HashSet<>())
                .flatMapMany(currentUserIds -> {
                    return committeeGrpcClientService.getCommitteeInfo(committeeId)
                            .map(committeeInfo -> committeeInfo.getPeriodId())
                            .onErrorReturn("unknown")
                            .flatMapMany(currentPeriodId -> {
                                return committeeGrpcClientService.getAllCommitteesWithMembersByPeriod(currentPeriodId)
                                        .map(response -> {
                                            Map<String, String> userToCommitteeMap = new HashMap<>();
                                            for (CommitteeWithMembers committee : response.getCommitteesList()) {
                                                if (!committee.getId().equals(committeeId)) {
                                                    for (String userId : committee.getMemberIdsList()) {
                                                        userToCommitteeMap.put(userId, committee.getName());
                                                    }
                                                }
                                            }
                                            return userToCommitteeMap;
                                        })
                                        .onErrorReturn(new HashMap<>())
                                        .flatMapMany(userToCommitteeMap -> {
                    log.info("[GET-AVAILABLE-COMMITTEE-MEMBERS] Current members in committee {}: {}", committeeId, currentUserIds);

                    Flux<User> availableMembers = allCommitteeMembers
                            .filter(user -> !currentUserIds.contains(user.getId()));

                    if (keyword != null && !keyword.trim().isEmpty() && degrees != null && !degrees.trim().isEmpty()) {
                        String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
                        availableMembers = availableMembers.filter(user -> {
                            String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                            String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                            boolean matchesKeyword = normalizedFullName.contains(normalizedKeyword) || 
                                                   normalizedUsername.contains(normalizedKeyword);
                            boolean matchesDegrees = user.getDegrees() != null && 
                                                   user.getDegrees().stream()
                                                           .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase()));
                            return matchesKeyword && matchesDegrees;
                        });
                    }
                    else if (keyword != null && !keyword.trim().isEmpty()) {
                        String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
                        availableMembers = availableMembers.filter(user -> {
                            String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                            String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                            return normalizedFullName.contains(normalizedKeyword) || 
                                   normalizedUsername.contains(normalizedKeyword);
                        });
                    }
                    else if (degrees != null && !degrees.trim().isEmpty()) {
                        availableMembers = availableMembers.filter(user -> 
                            user.getDegrees() != null && 
                            user.getDegrees().stream()
                                    .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase())));
                    }

                    return availableMembers.map(user -> {
                        String committeeName = userToCommitteeMap.get(user.getId());
                        boolean inOtherCommittee = committeeName != null;
                        
                        ResCommitteeMemberDTO dto = ResCommitteeMemberDTO.builder()
                                .id(user.getId())
                                .username(user.getUsername())
                                .fullName(user.getFullName())
                                .email(user.getEmail())
                                .isInternal(user.getIsInternal())
                                .organization(user.getOrganization())
                                .degrees(user.getDegrees())
                                .phoneNumber(user.getPhoneNumber())
                                .inOtherCommittee(inOtherCommittee)
                                .committeeName(committeeName)
                                .build();
                        
                        return dto;
                    })
                            .sort((a, b) -> {
                                if ("firstName".equals(sortBy)) {
                                    String nameA = NameUtils.extractFirstName(a.getFullName());
                                    String nameB = NameUtils.extractFirstName(b.getFullName());
                                    return direction == Sort.Direction.ASC ? 
                                        nameA.compareToIgnoreCase(nameB) : 
                                        nameB.compareToIgnoreCase(nameA);
                                }
                                return direction == Sort.Direction.ASC ? 
                                    a.getFullName().compareToIgnoreCase(b.getFullName()) : 
                                    b.getFullName().compareToIgnoreCase(a.getFullName());
                            });
                                        });
                            });
                })
                .doOnError(error -> log.error("[GET-AVAILABLE-COMMITTEE-MEMBERS] Error: {}", error.getMessage()));
    }

    @Override
    public Mono<Boolean> updateCommitteeMemberStatus(ReqUpdateCommitteeMemberDTO request) {
        log.info("Updating committee member status for user IDs: {}", request.getUserIds());
        
        return Flux.fromIterable(request.getUserIds())
                .flatMap(userId -> userRepository.findById(userId)
                        .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with ID: " + userId)))
                        .flatMap(user -> {
                            Boolean currentStatus = user.getIsCommitteeMember();
                            boolean isCurrentlyCommitteeMember = currentStatus != null && currentStatus;
                            user.setIsCommitteeMember(!isCurrentlyCommitteeMember);
                            
                            log.info("Updating user {} committee member status from {} to {}", 
                                    userId, currentStatus, !isCurrentlyCommitteeMember);
                            
                            return userRepository.save(user);
                        }))
                .then(Mono.just(true))
                .doOnSuccess(success -> 
                        log.info("Successfully updated committee member status for {} users", request.getUserIds().size()))
                .doOnError(error -> 
                        log.error("Error updating committee member status: {}", error.getMessage()))
                .onErrorReturn(false);
    }

    @Override
    public Mono<ResInstructorByIdDTO> getCommitteeMemberById(String committeeMemberId) {
        return userRepository.findById(committeeMemberId)
                .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()) && 
                               user.getIsCommitteeMember() != null && user.getIsCommitteeMember())
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy thành viên hội đồng với ID: " + committeeMemberId)))
                .map(userMapper::toResInstructorByIdDTO)
                .flatMap(dto -> {
                    FacultyFindByIdRequest facultyRequest = FacultyFindByIdRequest.newBuilder()
                            .setId(dto.getFacultyId())
                            .build();
                    FacultyFindByIdResponse facultyResponse = facultyServiceStub.findById(facultyRequest);
                    dto.setFacultyName(facultyResponse.getName());
                    dto.setFacultyCode(facultyResponse.getCode());
                    return Mono.just(dto);
                });
    }
}

