package vn.fit.iuh.thesis_service.controllers.committee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.committee.ScheduleInfoCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.ScheduleInfoUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.ScheduleInfoResponse;
import vn.fit.iuh.thesis_service.services.committee.ScheduleInfoService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/schedule-info")
public class ScheduleInfoController {

    private final ScheduleInfoService scheduleInfoService;

    @PostMapping
    public ResponseEntity<ScheduleInfoResponse> create(@Valid @RequestBody ScheduleInfoCreateRequest request) {
        return ResponseEntity.ok(scheduleInfoService.create(request));
    }

    @PutMapping("/{scheduleId}")
    public ResponseEntity<ScheduleInfoResponse> update(
            @PathVariable String scheduleId,
            @Valid @RequestBody ScheduleInfoUpdateRequest request) {
        return ResponseEntity.ok(scheduleInfoService.update(scheduleId, request));
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> delete(@PathVariable String scheduleId) {
        scheduleInfoService.delete(scheduleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{scheduleId}")
    public ResponseEntity<ScheduleInfoResponse> findById(@PathVariable String scheduleId) {
        return ResponseEntity.ok(scheduleInfoService.findById(scheduleId));
    }

    @GetMapping
    public ResponseEntity<List<ScheduleInfoResponse>> findAll() {
        return ResponseEntity.ok(scheduleInfoService.findAll());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ScheduleInfoResponse>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(scheduleInfoService.findByStatus(status));
    }
}
