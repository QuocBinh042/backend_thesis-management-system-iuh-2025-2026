package vn.fit.iuh.thesis_service.services.academic;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.fit.iuh.thesis_service.domain.academic.AcademicHistory;
import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicHistoryResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.academic.AcademicMapper;
import vn.fit.iuh.thesis_service.repositories.academic.AcademicHistoryRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class AcademicHistoryServiceImpl implements AcademicHistoryService {
    private final AcademicHistoryRepository academicHistoryRepository;
    private final AcademicMapper academicMapper;

    @Override
    public List<AcademicCreateResponse> createAcademicHistory(AcademicCreateRequest request) {
        AcademicHistory academicHistory = academicMapper.toEntity(request);

        AcademicHistory saved = academicHistoryRepository.save(academicHistory);

        AcademicCreateResponse response = academicMapper.toResponse(saved);

        return List.of(response);
    }

    @Override
    public AcademicHistoryResponse getAcademicHistoriesSnapshot(String userId, LocalDate effectiveDate) {
        log.info("[GET-ACADEMIC-HISTORY-SNAPSHOT] Finding academic history for userId={}, effectiveDate={}", userId, effectiveDate);
        
        Instant effectiveInstant = effectiveDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        
        List<AcademicHistory> history = academicHistoryRepository
                .findByUserIdAndEffectiveDateGreaterThanEqualOrderByEffectiveDateAsc(userId, effectiveInstant);

        log.info("[GET-ACADEMIC-HISTORY-SNAPSHOT] Found {} history records for userId={}, effectiveDate={}", 
                history.size(), userId, effectiveDate);

        if (history.isEmpty()) {
            log.info("[GET-ACADEMIC-HISTORY-SNAPSHOT] No academic history found for userId={}, will return null", userId);
            return null;
        }
        
        AcademicHistory selectedHistory = history.get(0);
        log.info("[GET-ACADEMIC-HISTORY-SNAPSHOT] Selected history with effectiveDate={} for userId={}, organization={}, position={}, degrees={}", 
                selectedHistory.getEffectiveDate(), userId, selectedHistory.getOrganization(), 
                selectedHistory.getPosition(), selectedHistory.getDegrees());
        
        return academicMapper.toAcademicHistoryResponse(selectedHistory);
    }

    @Override
    public List<AcademicHistoryResponse> getAllAcademicHistories(String userId) {
        List<AcademicHistory> histories = academicHistoryRepository.findByUserIdOrderByEffectiveDateDesc(userId);
        return histories.stream()
                .map(academicMapper::toAcademicHistoryResponse)
                .toList();
    }

    @Override
    public AcademicHistoryResponse update(String id, AcademicUpdateRequest request) {
        log.info("[UPDATE-ACADEMIC-HISTORY] Updating academic history with id={}", id);
        
        AcademicHistory academicHistory = academicHistoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AcademicHistory", "id", id));
        
        if (request.getEffectiveDate() != null) {
            academicHistory.setEffectiveDate(request.getEffectiveDate());
        }
        if (request.getOrganization() != null) {
            academicHistory.setOrganization(request.getOrganization());
        }
        if (request.getPosition() != null) {
            academicHistory.setPosition(request.getPosition());
        }
        if (request.getDegrees() != null) {
            academicHistory.setDegrees(request.getDegrees());
        }
        
        AcademicHistory updated = academicHistoryRepository.save(academicHistory);
        log.info("[UPDATE-ACADEMIC-HISTORY] Successfully updated academic history with id={}", id);
        
        return academicMapper.toAcademicHistoryResponse(updated);
    }

}
