package vn.fit.iuh.thesis_service.services.academic;

import java.util.List;

import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicCreateResponse;

public interface AcademicHistoryService {
    List<AcademicCreateResponse> createAcademicHistory(AcademicCreateRequest request);
}
