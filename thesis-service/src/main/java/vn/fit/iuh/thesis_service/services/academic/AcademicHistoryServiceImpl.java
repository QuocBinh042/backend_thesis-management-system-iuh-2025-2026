package vn.fit.iuh.thesis_service.services.academic;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.fit.iuh.thesis_service.domain.academic.AcademicHistory;
import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicHistoryResponse;
import vn.fit.iuh.thesis_service.mappers.academic.AcademicMapper;
import vn.fit.iuh.thesis_service.repositories.academic.AcademicHistoryRepository;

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
    public AcademicHistoryResponse getAcademicHistoriesSnapshot(String id, Instant effectiveDate) {
        List<AcademicHistory> history = academicHistoryRepository
                .findByUserIdAndEffectiveDateLessThanEqualOrderByEffectiveDateDesc(id, effectiveDate);

        if (history.isEmpty()) {
            return null;
        }
        return academicMapper.toAcademicHistoryResponse(history.get(0));
    }

    @Override
    public List<AcademicHistoryResponse> getAllAcademicHistories(String userId) {
        List<AcademicHistory> histories = academicHistoryRepository.findByUserIdOrderByEffectiveDateDesc(userId);
        return histories.stream()
                .map(academicMapper::toAcademicHistoryResponse)
                .toList();
    }

}
