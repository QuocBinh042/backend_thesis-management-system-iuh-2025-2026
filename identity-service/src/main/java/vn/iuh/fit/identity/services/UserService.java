package vn.iuh.fit.identity.services;

import org.springframework.data.domain.Sort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqCreateAccountDepartmentDTO;
import vn.iuh.fit.identity.domain.request.ReqCreateInstructor;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.request.ReqSaveInstructorsDTO;
import vn.iuh.fit.identity.domain.request.ReqSaveLecturesDTO;
import vn.iuh.fit.identity.domain.request.ReqSaveStudentsDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDegreesInstructorDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDetailsInstructorDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateUserDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateCommitteeMemberDTO;
import vn.iuh.fit.identity.domain.response.*;

import java.util.List;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserService.java
 * @date 6/4/2025 2:17 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

public interface UserService {
        Mono<User> getUserByUsernameReactive(String username);

        Mono<ResCreateUserDto> saveStudent(ReqCreateUserDto reqCreateUserDto);

        Mono<Boolean> saveStudents(List<ReqSaveStudentsDTO> reqSaveStudentsDTOList);

        Flux<ResStudentDTO> getAllStudents(String sortBy, Sort.Direction direction);

        Mono<PaginationResponse<ResStudentDTO>> filterUsers(
                        Map<String, String> filters,
                        String sortBy,
                        Sort.Direction direction,
                        int page,
                        int size);

        Mono<Boolean> saveInstructors(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS);

        Mono<Boolean> saveCommitteeMembers(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS);

        Mono<Boolean> saveLecturers(List<ReqSaveLecturesDTO> request);

        Flux<ResGetAllInstructorsDTO> getAllInstructors(
                        String sortBy,
                        Sort.Direction direction,
                        String facultyId);

        Mono<PaginationResponse<ResGetAllInstructorsDTO>> filterInstructors(
                        Map<String, String> filters,
                        String sortBy,
                        Sort.Direction direction,
                        int page,
                        int size);

        Mono<List<String>> findExistingUserIds(List<String> ids);

        Flux<ResGetAllInstructorsDTO> getAllInstructorsRegistrationPeriod(String facultyId);

        Mono<ResUserFindByIdDTO> findById(String id);

        Mono<ResUserByIdDTO> getUserById(String id);

        Mono<ResUserByIdDTO> findByIdAnyRole(String id);

        Flux<ResCreateAccountDepartmentDTO> createAccountDepartment(
                        ReqCreateAccountDepartmentDTO reqCreateAccountDepartmentDTOList);

        Mono<ResStudentFindByIdDTO> getStudentById(String id);

        Mono<ResStudentFindByIdDTO> updateStudent(String studentId, ReqCreateUserDto reqUpdateStudentDto);

        Mono<Boolean> incrementInstructorStudentCount(String instructorId, double addValue, boolean isDoctoral);

        Flux<ResUserByIdDTO> getAllUsers(String sortBy, Sort.Direction direction, String role, String keyword);

        Mono<Boolean> checkUsersExistByCohortId(String cohortId);

        Mono<Boolean> checkUsersExistByMajorId(String majorId);

        Mono<Boolean> checkUsersExistByFacultyId(String facultyId);

        Flux<ResGetAllInstructorsDTO> getInstructorsNotInRegistrationPeriod(
                        String periodId,
                        String facultyId,
                        String sortBy,
                        Sort.Direction direction,
                        int page,
                        int size,
                        String keyword,
                        String degrees);

        Flux<ResGetAllInstructorsDTO> getByLecturer(String facultyId, String sortBy, Sort.Direction direction,
                        String keyword, String degrees);

        Flux<ResGetAllInstructorsDTO> getAvailableLecturersForInstructor(String facultyId, String sortBy,
                        Sort.Direction direction, String keyword, String degrees);

        Flux<ResGetAllInstructorsDTO> getAvailableLecturersForCommitteeMember(String facultyId, String sortBy,
                        Sort.Direction direction, String keyword, String degrees);

        Mono<ResInstructorByIdDTO> getLecturerById(String lecturerId);

        Mono<User> createLecturer(ReqCreateInstructor reqCreateLecturer);

        Mono<ResInstructorByIdDTO> updateLecturer(String lecturerId,
                        ReqUpdateDetailsInstructorDTO reqUpdateDetailsInstructorDTO);

        Mono<ResInstructorByIdDTO> getCommitteeMemberById(String committeeMemberId);

        Flux<ResGetAllInstructorsDTO> getCommitteeMembers(String facultyId, String sortBy, Sort.Direction direction,
                        String keyword, String degrees);

        Flux<ResCommitteeMemberDTO> getAvailableCommitteeMembers(String facultyId, String committeeId, String sortBy,
                        Sort.Direction direction, String keyword, String degrees);

        Flux<ResGetAllInstructorsDTO> getAvailableCommitteeMembersByFaculty(String facultyId, String sortBy,
                        Sort.Direction direction, String keyword, String degrees);

        Mono<ResUserByIdDTO> updateUser(String userId, ReqUpdateUserDTO reqUpdateUserDTO);

        Mono<User> removeRoleFromUser(String userId, String roleName);

        Mono<Void> deleteUserById(String userId);

        Mono<User> createInstructor(ReqCreateInstructor reqCreateInstructor);

        Mono<User> createCommitteeMember(ReqCreateInstructor reqCreateInstructor);

        Mono<User> createExternalInstructor(ReqCreateInstructor reqCreateInstructor);

        Mono<ResInstructorByIdDTO> getInstructorById(String instructorId);

        Mono<ResInstructorByIdDTO> updateInstructor(String instructorId,
                        ReqUpdateDetailsInstructorDTO reqUpdateDetailsInstructorDTO);

        Mono<ResInstructorByIdDTO> updateDegreesInstructor(String instructorId,
                        ReqUpdateDegreesInstructorDTO reqUpdateDegreesInstructorDTO);

        Mono<ResAssignInstructorRoleToLecturerDTO> assignInstructorRoleToLecturer(String lecturerId);

        Mono<Boolean> updateCommitteeMemberStatus(ReqUpdateCommitteeMemberDTO request);

        Mono<List<String>> getStudentIdsByCohortAndMajor(String cohortId, String majorId);
        Mono<List<String>> getStudentIdsByFaculty(String facultyId);
        Mono<List<String>> getStudentIdsByMajor(String majorId);
        Mono<List<String>> getStudentIdsByCohort(String cohortId);
        Mono<List<String>> getStudentIdsByClassGroup(String classGroupId);
        Mono<List<String>> getAllStudentIds();
        Mono<List<String>> getStudentIdsByDegreeLevel(String degreeLevel);
        Mono<List<String>> getStudentIdsByMasterTrack(String masterTrack);
        Mono<List<String>> getStudentIdsByDegreeLevelAndMasterTrack(String degreeLevel, String masterTrack);

        Mono<ResUserByEmailDTO> findByEmail(String email);

}
