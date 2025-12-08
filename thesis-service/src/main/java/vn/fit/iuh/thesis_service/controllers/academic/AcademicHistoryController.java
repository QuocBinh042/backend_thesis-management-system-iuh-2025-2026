package vn.fit.iuh.thesis_service.controllers.academic;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicHistoryResponse;
import vn.fit.iuh.thesis_service.services.academic.AcademicHistoryService;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/academic-histories")
@RequiredArgsConstructor
public class AcademicHistoryController {
    private final AcademicHistoryService academicHistoryService;

    @PostMapping()
    public ResponseEntity<List<AcademicCreateResponse>> createAcademicHistory(
            @RequestBody AcademicCreateRequest request) {
        List<AcademicCreateResponse> responses = academicHistoryService.createAcademicHistory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(responses);
    }

    @GetMapping("/effective-snapshot")
    public ResponseEntity<AcademicHistoryResponse> getAcademicHistoriesSnapshot(
            @RequestParam(name = "userId") String userId,
            @RequestParam(name = "effectiveDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveDate) {
        AcademicHistoryResponse response = academicHistoryService.getAcademicHistoriesSnapshot(userId,
                effectiveDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AcademicHistoryResponse>> getAllAcademicHistories(
            @PathVariable("userId") String userId) {
        List<AcademicHistoryResponse> responses = academicHistoryService.getAllAcademicHistories(userId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicHistoryResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody AcademicUpdateRequest request) {
        AcademicHistoryResponse response = academicHistoryService.update(id, request);
        return ResponseEntity.ok(response);
    }

}
