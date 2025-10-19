package vn.fit.iuh.thesis_service.repositories.academic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupRepository.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface ClassGroupRepository extends MongoRepository<ClassGroup, String> {
    ClassGroup findByCode(String code);

    Page<ClassGroup> findByCohortId(String cohortId, Pageable pageable);

    Page<ClassGroup> findByMajorId(String majorId, Pageable pageable);

    Page<ClassGroup> findByActive(Boolean active, Pageable pageable);

    @Query("{'cohortId': ?0, 'majorId': ?1, 'active': ?2}")
    Page<ClassGroup> findByCohortIdAndMajorIdAndActive(String cohortId, String majorId, Boolean active, Pageable pageable);

    @Query("{'$or': [{'code': {$regex: ?0, $options: 'i'}}, {'name': {$regex: ?0, $options: 'i'}}]}")
    Page<ClassGroup> search(String keyword, Pageable pageable);


    @Query("{'majorId': ?0, 'active': ?1}")
    List<ClassGroup> findAllByMajorIdAndActive(String majorId, Boolean active);

    List<ClassGroup> findAllByMajorId(String majorId);

    List<ClassGroup> findAllByCohortId(String cohortId);

    List<ClassGroup> findAllByCohortIdAndMajorId(String cohortId, String majorId);

    @Query("{'cohortId': ?0, 'majorId': ?1, '$or': [{'code': {$regex: ?2, $options: 'i'}}, {'name': {$regex: ?2, $options: 'i'}}]}")
    List<ClassGroup> findAllByCohortIdAndMajorIdAndKeyword(String cohortId, String majorId, String keyword);

    @Query("{'$and': [" +
            "{'$or': [" +
            "{'facultyId': {$exists: false}}, " +
            "{'facultyId': ?0}" +
            "]}, " +
            "{'$or': [" +
            "{'degreeLevel': {$exists: false}}, " +
            "{'degreeLevel': ?1}" +
            "]}, " +
            "{'$or': [" +
            "{'keyword': {$exists: false}}, " +
            "{'code': {$regex: ?2, $options: 'i'}}, " +
            "{'name': {$regex: ?2, $options: 'i'}}" +
            "]}" +
            "]}")
    Page<ClassGroup> findByFilterWithKeyword(String facultyId, String degreeLevel, String keyword, Pageable pageable);

    @Query("{'majorId': {$in: ?0}}")
    List<ClassGroup> findByMajorIdIn(List<String> majorIds);

    @Query("{'cohortId': {$in: ?0}}")
    List<ClassGroup> findByCohortIdIn(List<String> cohortIds);

    @Query("{'majorId': {$in: ?0}, 'cohortId': {$in: ?1}}")
    List<ClassGroup> findByMajorIdInAndCohortIdIn(List<String> majorIds, List<String> cohortIds);

    @Query("{'majorId': {$in: ?0}, '$or': [{'code': {$regex: ?1, $options: 'i'}}, {'name': {$regex: ?1, $options: 'i'}}]}")
    List<ClassGroup> findByMajorIdInAndKeyword(List<String> majorIds, String keyword);

    @Query("{'cohortId': {$in: ?0}, '$or': [{'code': {$regex: ?1, $options: 'i'}}, {'name': {$regex: ?1, $options: 'i'}}]}")
    List<ClassGroup> findByCohortIdInAndKeyword(List<String> cohortIds, String keyword);

    @Query("{'majorId': {$in: ?0}, 'cohortId': {$in: ?1}, '$or': [{'code': {$regex: ?2, $options: 'i'}}, {'name': {$regex: ?2, $options: 'i'}}]}")
    List<ClassGroup> findByMajorIdInAndCohortIdInAndKeyword(List<String> majorIds, List<String> cohortIds, String keyword);
}
