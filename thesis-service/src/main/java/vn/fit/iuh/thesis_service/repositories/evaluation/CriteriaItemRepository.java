package vn.fit.iuh.thesis_service.repositories.evaluation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import vn.fit.iuh.thesis_service.domain.evaluation.CriteriaItem;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CriteriaItemRepository.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CriteriaItemRepository extends MongoRepository<CriteriaItem, String> {

    List<CriteriaItem> findByIsRequiredTrue();

    Page<CriteriaItem> findByWeightGreaterThan(Double weight, Pageable pageable);

    List<CriteriaItem> findAllByOrderByDisplayOrderAsc();
}
