package vn.fit.iuh.thesis_service.services.academic;

import java.time.LocalDate;
import java.util.List;

import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicHistoryResponse;

public interface AcademicHistoryService {
    List<AcademicCreateResponse> createAcademicHistory(AcademicCreateRequest request);

    AcademicHistoryResponse getAcademicHistoriesSnapshot(String userId, LocalDate effectiveDate);
    
    List<AcademicHistoryResponse> getAllAcademicHistories(String userId);
    
    AcademicHistoryResponse update(String id, AcademicUpdateRequest request);
}
