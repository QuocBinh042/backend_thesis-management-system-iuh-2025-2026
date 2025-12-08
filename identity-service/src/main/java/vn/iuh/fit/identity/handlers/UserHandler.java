package vn.iuh.fit.identity.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.configurations.RequestValidator;
import vn.iuh.fit.identity.domain.request.ReqCreateAccountDepartmentDTO;
import vn.iuh.fit.identity.domain.request.ReqCreateInstructor;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.request.ReqDeleteRoleByUserDTO;
import vn.iuh.fit.identity.domain.request.ReqSaveInstructorsDTO;
import vn.iuh.fit.identity.domain.request.ReqSaveLecturesDTO;
import vn.iuh.fit.identity.domain.request.ReqSaveStudentsDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDegreesInstructorDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDetailsInstructorDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateUserDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateCommitteeMemberDTO;
import vn.iuh.fit.identity.domain.response.*;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.services.PaginationService;
import vn.iuh.fit.identity.services.UserService;

import java.util.HashMap;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserHandler.java
 * @date 6/4/2025 2:10 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class UserHandler {
        private final UserService userService;
        private final RequestValidator validator;
        private final PaginationService paginationService;

        public Mono<ServerResponse> saveStudent(ServerRequest request) {
                return request.bodyToMono(ReqCreateUserDto.class)
                                .flatMap(validator::validate)
                                .flatMap(userService::saveStudent)
                                .flatMap(savedUser -> ServerResponse.ok().bodyValue(savedUser));
        }

        public Mono<ServerResponse> saveStudents(ServerRequest request) {
                log.info("aaaaaaaaaaaaaaaaaaaaaaaaa");
                return request.bodyToFlux(ReqSaveStudentsDTO.class)
                                .collectList()
                                .flatMap(validator::validateAll)
                                .flatMap(userService::saveStudents)
                                .flatMap(savedUsers -> ServerResponse.ok().bodyValue(savedUsers));
        }

        public Mono<ServerResponse> getAllStudents(ServerRequest request) {
                int page = Integer.parseInt(request.queryParam("page").orElse("1"));
                int size = Integer.parseInt(request.queryParam("size").orElse("10"));
                String sortBy = request.queryParam("sortBy").orElse("createdAt");
                String dir = request.queryParam("dir").orElse("desc");
                Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;

                return paginationService.paginateReactive(
                                userService.getAllStudents(sortBy, direction), page, size)
                                .flatMap(res -> ServerResponse.ok().bodyValue(res));
        }

        public Mono<ServerResponse> filterUsers(ServerRequest request) {
                Map<String, String> filters = new HashMap<>();
                request.queryParams().forEach((key, values) -> {
                        if (!values.isEmpty()) {
                                filters.put(key, values.get(0));
                        }
                });

                String sortBy = request.queryParam("sortBy").orElse(null);
                Sort.Direction direction = Sort.Direction.fromOptionalString(
                                request.queryParam("dir").orElse(null)).orElse(null);

                int page = request.queryParam("page").map(Integer::parseInt).orElse(1);
                int size = request.queryParam("size").map(Integer::parseInt).orElse(10);

                Mono<PaginationResponse<ResStudentDTO>> result = userService.filterUsers(filters, sortBy, direction,
                                page, size);

                return ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(result, PaginationResponse.class);
        }

        public Mono<ServerResponse> saveInstructors(ServerRequest request) {
                return request.bodyToFlux(ReqSaveInstructorsDTO.class)
                                .collectList()
                                .flatMap(validator::validateAll)
                                .flatMap(userService::saveInstructors)
                                .flatMap(savedUsers -> ServerResponse.ok().bodyValue(savedUsers));
        }

        public Mono<ServerResponse> saveCommitteeMembers(ServerRequest request) {
                return request.bodyToFlux(ReqSaveInstructorsDTO.class)
                                .collectList()
                                .flatMap(validator::validateAll)
                                .flatMap(userService::saveCommitteeMembers)
                                .flatMap(savedUsers -> ServerResponse.ok().bodyValue(savedUsers));
        }

        public Mono<ServerResponse> saveLecturers(ServerRequest request) {
                return request.bodyToFlux(ReqSaveLecturesDTO.class)
                                .collectList()
                                .flatMap(validator::validateAll)
                                .flatMap(userService::saveLecturers)
                                .flatMap(savedUsers -> ServerResponse.ok().bodyValue(savedUsers));
        }

        public Mono<ServerResponse> getAllInstructors(ServerRequest request) {
                PaginationParams params = extractPaginationParams(request, "createdAt", "desc");
                
                return authenticateAndExecute(request, userDto -> {
                        String facultyId = userDto.getFacultyId();
                        return paginationService.paginateReactive(
                                userService.getAllInstructors(params.sortBy, params.direction, facultyId),
                                params.page, params.size);
                });
        }

        public Mono<ServerResponse> filterInstructors(ServerRequest request) {
                Map<String, String> filters = new HashMap<>();
                request.queryParams().forEach((key, values) -> {
                        if (!values.isEmpty()) {
                                filters.put(key, values.get(0));
                        }
                });

                String sortBy = request.queryParam("sortBy").orElse(null);
                Sort.Direction direction = Sort.Direction.fromOptionalString(
                                request.queryParam("dir").orElse(null)).orElse(null);

                int page = request.queryParam("page").map(Integer::parseInt).orElse(1);
                int size = request.queryParam("size").map(Integer::parseInt).orElse(10);

                Mono<PaginationResponse<ResGetAllInstructorsDTO>> result = userService.filterInstructors(filters,
                                sortBy, direction, page, size);

                return ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(result, PaginationResponse.class);
        }

        public Mono<ServerResponse> getAllInstructorsRegistrationPeriod(ServerRequest request) {
                return request.principal()
                                .cast(JwtAuthenticationToken.class)
                                .flatMap(token -> {
                                        Jwt jwt = token.getToken();
                                        String userId = jwt.getSubject();

                                        return userService.getUserById(userId)
                                                        .flatMap(user -> {
                                                                String facultyId = user.getFacultyId();
                                                                Flux<ResGetAllInstructorsDTO> result = userService
                                                                                .getAllInstructorsRegistrationPeriod(
                                                                                                facultyId);

                                                                return ServerResponse.ok()
                                                                                .contentType(MediaType.APPLICATION_JSON)
                                                                                .body(result, ResGetAllInstructorsDTO.class);
                                                        });
                                });
        }

        public Mono<ServerResponse> getUserById(ServerRequest request) {
                String userId = request.pathVariable("id");
                return userService.getUserById(userId)
                                .flatMap(user -> ServerResponse.ok().bodyValue(user))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> createAccountDepartments(ServerRequest request) {
                return request.bodyToMono(ReqCreateAccountDepartmentDTO.class)
                                .flatMap(validator::validate)
                                .flatMapMany(userService::createAccountDepartment)
                                .collectList()
                                .flatMap(results -> ServerResponse.ok().bodyValue(results))
                                .switchIfEmpty(ServerResponse.badRequest().build());
        }

        public Mono<ServerResponse> getStudentById(ServerRequest request) {
                String studentId = request.pathVariable("id");
                return userService.getStudentById(studentId)
                                .flatMap(student -> ServerResponse.ok().bodyValue(student))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> getAllUsers(ServerRequest request) {
                int page = Integer.parseInt(request.queryParam("page").orElse("1"));
                int size = Integer.parseInt(request.queryParam("size").orElse("50"));
                String sortBy = request.queryParam("sortBy").orElse("createdAt");
                String dir = request.queryParam("dir").orElse("desc");
                String role = request.queryParam("role").orElse(null);
                String keyword = request.queryParam("keyword").orElse(null);
                Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;

                return paginationService.paginateReactive(
                                userService.getAllUsers(sortBy, direction, role, keyword), page, size)
                                .flatMap(res -> ServerResponse.ok().bodyValue(res));
        }

        public Mono<ServerResponse> updateUser(ServerRequest request) {
                String userId = request.pathVariable("id");
                return request.bodyToMono(ReqUpdateUserDTO.class)
                                .flatMap(req -> userService.updateUser(userId, req))
                                .flatMap(updatedUser -> ServerResponse.ok().bodyValue(updatedUser))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> deleteUser(ServerRequest request) {
                String userId = request.pathVariable("id");
                return request.bodyToMono(ReqDeleteRoleByUserDTO.class)
                                .flatMap(req -> userService.removeRoleFromUser(userId, req.getRoleName()))
                                .flatMap(updatedUser -> ServerResponse.ok().bodyValue(updatedUser))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> deleteUserById(ServerRequest request) {
                String userId = request.pathVariable("id");
                return userService.deleteUserById(userId)
                                .then(ServerResponse.ok().bodyValue(Map.of("message", "Xóa người dùng thành công")))
                                .onErrorResume(error -> {
                                        if (error instanceof UserNotFoundException) {
                                                return ServerResponse.status(HttpStatus.NOT_FOUND)
                                                                .bodyValue(Map.of("error", error.getMessage()));
                                        }
                                        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                                        .bodyValue(Map.of("error", "Có lỗi xảy ra khi xóa người dùng"));
                                });
        }

        public Mono<ServerResponse> createInstructor(ServerRequest request) {
                return request.bodyToMono(ReqCreateInstructor.class)
                                .flatMap(validator::validate)
                                .flatMap(userService::createInstructor)
                                .flatMap(savedUser -> ServerResponse.ok().bodyValue(savedUser));

        }

        public Mono<ServerResponse> createCommitteeMember(ServerRequest request) {
                return request.bodyToMono(ReqCreateInstructor.class)
                                .flatMap(validator::validate)
                                .flatMap(userService::createCommitteeMember)
                                .flatMap(savedUser -> ServerResponse.ok().bodyValue(savedUser));
        }

        public Mono<ServerResponse> createExternalInstructor(ServerRequest request) {
                return request.bodyToMono(ReqCreateInstructor.class)
                                .flatMap(validator::validate)
                                .flatMap(userService::createExternalInstructor)
                                .flatMap(savedUser -> userService.getInstructorById(savedUser.getId()))
                                .flatMap(instructor -> ServerResponse.ok().bodyValue(instructor));
        }

        public Mono<ServerResponse> updateStudent(ServerRequest request) {
                String studentId = request.pathVariable("id");
                log.info("Updating student with ID: {}", studentId);
                return request.bodyToMono(ReqCreateUserDto.class)
                                .doOnNext(req -> log.info("Received update request: {}", req))
                                .flatMap(validator::validate)
                                .flatMap(req -> userService.updateStudent(studentId, req))
                                .doOnSuccess(result -> log.info("Successfully updated student: {}", studentId))
                                .doOnError(error -> log.error("Error updating student {}: {}", studentId, error.getMessage()))
                                .flatMap(updatedStudent -> ServerResponse.ok().bodyValue(updatedStudent))
                                .onErrorResume(error -> {
                                        log.error("Failed to update student {}: {}", studentId, error.getMessage());
                                        return ServerResponse.status(HttpStatus.BAD_REQUEST)
                                                .bodyValue(Map.of("error", error.getMessage()));
                                });
        }

        public Mono<ServerResponse> getInstructorById(ServerRequest request) {
                String instructorId = request.pathVariable("id");
                return userService.getInstructorById(instructorId)
                                .flatMap(instructor -> ServerResponse.ok().bodyValue(instructor))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> updateInstructor(ServerRequest request) {
                String instructorId = request.pathVariable("id");
                return request.bodyToMono(ReqUpdateDetailsInstructorDTO.class)
                                .flatMap(req -> userService.updateInstructor(instructorId, req))
                                .flatMap(updatedInstructor -> ServerResponse.ok().bodyValue(updatedInstructor))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> updateDegreesInstructor(ServerRequest request) {
                String instructorId = request.pathVariable("id");
                return request.bodyToMono(ReqUpdateDegreesInstructorDTO.class)
                                .flatMap(req -> userService.updateDegreesInstructor(instructorId, req))
                                .flatMap(updatedInstructor -> ServerResponse.ok().bodyValue(updatedInstructor))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> assignInstructorRoleToLecturer(ServerRequest request) {
                String id = request.pathVariable("id");

                return userService.assignInstructorRoleToLecturer(id)
                                .flatMap(updatedUser -> ServerResponse.ok().bodyValue(updatedUser))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> getByLecturer(ServerRequest request) {
                PaginationParams params = extractPaginationParams(request);
                String keyword = request.queryParam("keyword").orElse(null);
                String degrees = request.queryParam("degrees").orElse(null);
                
                return authenticateAndExecute(request, currentUser -> 
                        paginationService.paginateReactive(
                                userService.getByLecturer(params.facultyId, params.sortBy, params.direction, keyword, degrees),
                                params.page, params.size));
        }

        public Mono<ServerResponse> getAvailableLecturersForInstructor(ServerRequest request) {
                PaginationParams params = extractPaginationParams(request);
                String keyword = request.queryParam("keyword").orElse(null);
                String degrees = request.queryParam("degrees").orElse(null);
                
                return authenticateAndExecute(request, currentUser -> 
                        paginationService.paginateReactive(
                                userService.getAvailableLecturersForInstructor(params.facultyId, params.sortBy, params.direction, keyword, degrees),
                                params.page, params.size));
        }

        public Mono<ServerResponse> getAvailableLecturersForCommitteeMember(ServerRequest request) {
                PaginationParams params = extractPaginationParams(request);
                String keyword = request.queryParam("keyword").orElse(null);
                String degrees = request.queryParam("degrees").orElse(null);
                
                return authenticateAndExecute(request, currentUser -> 
                        paginationService.paginateReactive(
                                userService.getAvailableLecturersForCommitteeMember(params.facultyId, params.sortBy, params.direction, keyword, degrees),
                                params.page, params.size));
        }

        public Mono<ServerResponse> getLecturerById(ServerRequest request) {
                String lecturerId = request.pathVariable("id");
                return userService.getLecturerById(lecturerId)
                                .flatMap(lecturer -> ServerResponse.ok().bodyValue(lecturer))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> getCommitteeMemberById(ServerRequest request) {
                String committeeMemberId = request.pathVariable("id");
                return userService.getCommitteeMemberById(committeeMemberId)
                                .flatMap(committeeMember -> ServerResponse.ok().bodyValue(committeeMember))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> createLecturer(ServerRequest request) {
                return request.bodyToMono(ReqCreateInstructor.class)
                                .flatMap(validator::validate)
                                .flatMap(userService::createLecturer)
                                .flatMap(savedUser -> ServerResponse.ok().bodyValue(savedUser));
        }

        public Mono<ServerResponse> updateLecturer(ServerRequest request) {
                String lecturerId = request.pathVariable("id");
                return request.bodyToMono(ReqUpdateDetailsInstructorDTO.class)
                                .flatMap(validator::validate)
                                .flatMap(req -> userService.updateLecturer(lecturerId, req))
                                .flatMap(updatedLecturer -> ServerResponse.ok().bodyValue(updatedLecturer))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
        }

        public Mono<ServerResponse> getCommitteeMembers(ServerRequest request) {
                PaginationParams params = extractPaginationParams(request);
                String keyword = request.queryParam("keyword").orElse(null);
                String degrees = request.queryParam("degrees").orElse(null);
                String facultyId = request.pathVariable("facultyId");
                
                return paginationService.paginateReactive(
                        userService.getCommitteeMembers(facultyId, params.sortBy, params.direction, keyword, degrees),
                        params.page, params.size)
                        .flatMap(res -> ServerResponse.ok().bodyValue(res));
        }

        public Mono<ServerResponse> getAvailableCommitteeMembers(ServerRequest request) {
                PaginationParams params = extractPaginationParams(request);
                String keyword = request.queryParam("keyword").orElse(null);
                String degrees = request.queryParam("degrees").orElse(null);
                String committeeId = request.pathVariable("committeeId");
                String facultyId = request.queryParam("facultyId").orElse(null);
                
                if (facultyId == null || facultyId.isBlank()) {
                        return ServerResponse.badRequest().bodyValue("facultyId is required");
                }
                
                return paginationService.paginateReactive(
                        userService.getAvailableCommitteeMembers(facultyId, committeeId, params.sortBy, params.direction, keyword, degrees),
                        params.page, params.size)
                        .flatMap(res -> ServerResponse.ok().bodyValue(res));
        }

        public Mono<ServerResponse> getAvailableCommitteeMembersByFaculty(ServerRequest request) {
                PaginationParams params = extractPaginationParams(request);
                String keyword = request.queryParam("keyword").orElse(null);
                String degrees = request.queryParam("degrees").orElse(null);
                String facultyId = request.pathVariable("facultyId");
                
                if (facultyId == null || facultyId.isBlank()) {
                        return ServerResponse.badRequest().bodyValue("facultyId is required");
                }
                
                return paginationService.paginateReactive(
                        userService.getAvailableCommitteeMembersByFaculty(facultyId, params.sortBy, params.direction, keyword, degrees),
                        params.page, params.size)
                        .flatMap(res -> ServerResponse.ok().bodyValue(res));
        }

        public Mono<ServerResponse> getInstructorsNotInPeriod(ServerRequest request) {
                String periodId = request.pathVariable("periodId");
                int page = request.queryParam("page").map(Integer::parseInt).orElse(1);
                int size = request.queryParam("size").map(Integer::parseInt).orElse(10);
                String sortBy = request.queryParam("sortBy").orElse("firstName");
                String dir = request.queryParam("dir").orElse("asc");
                Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
                String keyword = request.queryParam("keyword").orElse(null);
                String degrees = request.queryParam("degrees").orElse(null);
                String facultyIdParam = request.queryParam("facultyId").orElse(null);

                if (facultyIdParam == null || facultyIdParam.isBlank()) {
                        return ServerResponse.badRequest().bodyValue("facultyId is required");
                }

                return paginationService.paginateReactive(
                                userService.getInstructorsNotInRegistrationPeriod(periodId, facultyIdParam, sortBy, direction, page, size, keyword, degrees),
                                page, size)
                                .flatMap(res -> ServerResponse.ok().bodyValue(res));
        }


        private PaginationParams extractPaginationParams(ServerRequest request) {
                return extractPaginationParams(request, "firstName", "asc");
        }

        private PaginationParams extractPaginationParams(ServerRequest request, String defaultSortBy, String defaultDir) {
                int page = request.queryParam("page").map(Integer::parseInt).orElse(1);
                int size = request.queryParam("size").map(Integer::parseInt).orElse(10);
                String facultyId = request.queryParam("facultyId").orElse(null);
                String sortBy = request.queryParam("sortBy").orElse(defaultSortBy);
                String dir = request.queryParam("dir").orElse(defaultDir);
                Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
                long skip = (long) (page - 1) * size;

                return new PaginationParams(page, size, facultyId, sortBy, direction, skip);
        }

        private <T> Mono<ServerResponse> authenticateAndExecute(ServerRequest request, 
                java.util.function.Function<ResUserByIdDTO, Mono<T>> businessLogic) {
                
                return request.principal()
                                .cast(JwtAuthenticationToken.class)
                                .flatMap(token -> {
                                        String userId = token.getToken().getSubject();
                                        return userService.getUserById(userId)
                                                        .flatMap(businessLogic)
                                                        .map(ServerResponse.ok()::bodyValue)
                                                        .flatMap(mono -> mono);
                                })
                                .switchIfEmpty(ServerResponse.status(HttpStatus.UNAUTHORIZED).build());
        }

        public Mono<ServerResponse> updateCommitteeMemberStatus(ServerRequest request) {
                return request.bodyToMono(ReqUpdateCommitteeMemberDTO.class)
                                .flatMap(validator::validate)
                                .flatMap(userService::updateCommitteeMemberStatus)
                                .flatMap(success -> ServerResponse.ok().bodyValue(success))
                                .switchIfEmpty(ServerResponse.badRequest().build());
        }

        private record PaginationParams(int page, int size, String facultyId, String sortBy, 
                Sort.Direction direction, long skip) {}

}
