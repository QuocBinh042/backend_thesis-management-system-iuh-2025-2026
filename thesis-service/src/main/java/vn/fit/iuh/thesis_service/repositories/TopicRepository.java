package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.Topic;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicRepository.java
 * @date 6/8/2025 4:47 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface TopicRepository extends MongoRepository<Topic, String> {
    boolean existsByTitle(String title);
    
    Page<Topic> findByStudentId(String studentId, Pageable pageable);
    
    Page<Topic> findByStatus(TopicStatus status, Pageable pageable);
    
    @Query("{'$or': [{'title': {$regex: ?0, $options: 'i'}}, {'titleEn': {$regex: ?0, $options: 'i'}}, {'description': {$regex: ?0, $options: 'i'}}]}")
    Page<Topic> search(String keyword, Pageable pageable);
    
    @Query("{'studentId': ?0, 'status': ?1}")
    Page<Topic> findByStudentIdAndStatus(String studentId, TopicStatus status, Pageable pageable);
}
