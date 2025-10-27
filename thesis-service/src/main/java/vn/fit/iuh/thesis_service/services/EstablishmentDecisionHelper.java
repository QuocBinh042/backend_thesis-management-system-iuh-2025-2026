package vn.fit.iuh.thesis_service.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;
import vn.fit.iuh.thesis_service.domain.committee.Decision;
import vn.fit.iuh.thesis_service.repositories.committee.DecisionRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Helper service for retrieving ESTABLISHMENT decision dates
 * Used for snapshot logic to get historical data at the time when committee was established
 * 
 * @author IUH Software Development Team
 * @version 1.0
 * @file EstablishmentDecisionHelper.java
 * @date 12/12/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EstablishmentDecisionHelper {
    
    private final DecisionRepository decisionRepository;

    public LocalDate getEstablishmentDecisionDate(String periodId) {
        if (periodId == null) {
            log.debug("[ESTABLISHMENT-DECISION] No periodId provided");
            return null;
        }
        
        try {
            List<Decision> establishmentDecisions = 
                decisionRepository.findByPeriodIdAndDecisionType(periodId, DecisionType.ESTABLISHMENT);
            
            if (!establishmentDecisions.isEmpty()) {
                LocalDate decisionDate = establishmentDecisions.get(0).getDecisionDate();
                log.info("[ESTABLISHMENT-DECISION] Found ESTABLISHMENT decision for period {}, decisionDate: {}", 
                    periodId, decisionDate);
                return decisionDate;
            } else {
                log.warn("[ESTABLISHMENT-DECISION] No ESTABLISHMENT decision found for period {}", periodId);
                return null;
            }
        } catch (Exception e) {
            log.error("[ESTABLISHMENT-DECISION] Error finding ESTABLISHMENT decision for period {}: {}", 
                periodId, e.getMessage());
            return null;
        }
    }
}

