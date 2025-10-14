package vn.fit.iuh.thesis_service.services.committee;

import vn.fit.iuh.thesis_service.dtos.request.committee.ScheduleInfoCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.ScheduleInfoUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.ScheduleInfoResponse;

import java.util.List;

public interface ScheduleInfoService {

    ScheduleInfoResponse create(ScheduleInfoCreateRequest request);

    ScheduleInfoResponse update(String scheduleId, ScheduleInfoUpdateRequest request);

    void delete(String scheduleId);

    ScheduleInfoResponse findById(String scheduleId);

    List<ScheduleInfoResponse> findAll();

    List<ScheduleInfoResponse> findByStatus(String status);

    List<ScheduleInfoResponse> findByCommitteeId(String committeeId);
}
