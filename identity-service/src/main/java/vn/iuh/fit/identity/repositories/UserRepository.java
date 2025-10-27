package vn.iuh.fit.identity.repositories;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.User;


/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserRepository.java
 * @date 5/7/2025 3:27 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

public interface UserRepository extends ReactiveMongoRepository<User, String> {
    Mono<User> findByUsername(String username);

    Mono<User> findById(String id);

    Flux<User> findAllByRoles(String role, Sort sort);

    Flux<User> findAllByRoles(String role);

    Flux<User> findAllByRolesAndFacultyId(String role, String facultyId, Sort sort);

    Flux<User> findAllByRolesAndFacultyId(String role, String facultyId);

    Flux<User> findAllByRolesContains(String role);

    Flux<User> findAllByRolesContaining(String role);

    Flux<User> findAllByRolesContainingAndFacultyId(String role, String facultyId);

    Flux<User> findAllByRolesAndFacultyIdAndIsCommitteeMember(String role, String facultyId, Boolean isCommitteeMember, Sort sort);

    Flux<User> findAllByFacultyIdAndIsCommitteeMember(String facultyId, Boolean isCommitteeMember, Sort sort);

    @Query("{ 'facultyId': ?0, '$or': [ { 'isCommitteeMember': { '$ne': true } }, { 'isCommitteeMember': null } ] }")
    Flux<User> findAllByFacultyIdAndIsCommitteeMemberNotTrue(String facultyId, Sort sort);

    Flux<User> findAllByRolesAndFacultyIdAndFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(String role, String facultyId, String keyword, String keyword2, Sort sort);

    Flux<User> findAllByRolesAndFacultyIdAndIsCommitteeMemberAndFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(String role, String facultyId, Boolean isCommitteeMember, String keyword, String keyword2, Sort sort);

    Flux<User> findAllByRolesAndFacultyIdAndDegreesContaining(String role, String facultyId, String degree, Sort sort);

    Flux<User> findAllByRolesAndFacultyIdAndIsCommitteeMemberAndDegreesContaining(String role, String facultyId, Boolean isCommitteeMember, String degree, Sort sort);

    Mono<User> findByEmail(String email);

    Mono<Boolean> existsByCohortId(String cohortId);

    Mono<Boolean> existsByMajorId(String majorId);

    Mono<Boolean> existsByFacultyId(String facultyId);

    Flux<User> findByCohortIdAndMajorId(String cohortId, String majorId);

}
