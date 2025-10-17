package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.ScheduleStatus;
import vn.fit.iuh.thesis_service.domain.committee.ScheduleInfo;
import vn.fit.iuh.thesis_service.dtos.request.committee.ScheduleInfoCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.ScheduleInfoUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.ScheduleInfoResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.committee.ScheduleInfoMapper;
import vn.fit.iuh.thesis_service.repositories.committee.ScheduleInfoRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleInfoServiceImpl implements ScheduleInfoService {

    private final ScheduleInfoRepository scheduleInfoRepository;
    private final ScheduleInfoMapper scheduleInfoMapper;

    @Override
    @Transactional
    public ScheduleInfoResponse create(ScheduleInfoCreateRequest request) {
        log.info("[CREATE-SCHEDULE] Creating schedule info, scheduledDate={}", request.getScheduledDate());

        ScheduleInfo newSchedule = scheduleInfoMapper.toEntity(request);
        ScheduleInfo savedSchedule = scheduleInfoRepository.save(newSchedule);

        log.info("[CREATE-SCHEDULE] Successfully created schedule info, scheduleId={}, status={}",
                savedSchedule.getId(), savedSchedule.getStatus());

        return scheduleInfoMapper.toResponse(savedSchedule);
    }

    @Override
    @Transactional
    public ScheduleInfoResponse update(String scheduleId, ScheduleInfoUpdateRequest request) {
        log.info("[UPDATE-SCHEDULE] Updating schedule info, scheduleId={}", scheduleId);

        ScheduleInfo existingSchedule = scheduleInfoRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("ScheduleInfo", "id", scheduleId));

        scheduleInfoMapper.updateEntity(existingSchedule, request);

        ScheduleInfo updatedSchedule = scheduleInfoRepository.save(existingSchedule);

        log.info("[UPDATE-SCHEDULE] Successfully updated schedule info, scheduleId={}", scheduleId);
        return scheduleInfoMapper.toResponse(updatedSchedule);
    }

    @Override
    @Transactional
    public void delete(String scheduleId) {
        log.info("[DELETE-SCHEDULE] Deleting schedule info, scheduleId={}", scheduleId);

        if (!scheduleInfoRepository.existsById(scheduleId)) {
            throw new ResourceNotFoundException("ScheduleInfo", "id", scheduleId);
        }

        scheduleInfoRepository.deleteById(scheduleId);
        log.info("[DELETE-SCHEDULE] Successfully deleted schedule info, scheduleId={}", scheduleId);
    }

    @Override
    @Transactional(readOnly = true)
    public ScheduleInfoResponse findById(String scheduleId) {
        log.info("[FIND-SCHEDULE-BY-ID] Finding schedule info, scheduleId={}", scheduleId);

        ScheduleInfo schedule = scheduleInfoRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("ScheduleInfo", "id", scheduleId));

        return scheduleInfoMapper.toResponse(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleInfoResponse> findAll() {
        log.info("[FIND-ALL-SCHEDULES] Finding all schedule info");

        List<ScheduleInfo> schedules = scheduleInfoRepository.findAll();

        return schedules.stream()
                .map(scheduleInfoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleInfoResponse> findByStatus(String status) {
        log.info("[FIND-SCHEDULES-BY-STATUS] Finding schedules by status, status={}", status);

        ScheduleStatus scheduleStatus = ScheduleStatus.valueOf(status.toUpperCase());
        List<ScheduleInfo> schedules = scheduleInfoRepository.findByStatus(scheduleStatus);

        return schedules.stream()
                .map(scheduleInfoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleInfoResponse> findByCommitteeId(String committeeId) {
        log.info("[FIND-SCHEDULES-BY-COMMITTEE-ID] Finding schedules by committee ID, committeeId={}", committeeId);

        List<ScheduleInfo> schedules = scheduleInfoRepository.findByCommitteeId(committeeId);

        return schedules.stream()
                .map(scheduleInfoMapper::toResponse)
                .toList();
    }
}
