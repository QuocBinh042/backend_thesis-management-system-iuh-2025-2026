package vn.fit.iuh.thesis_service.controllers.academic;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicCreateResponse;
import vn.fit.iuh.thesis_service.services.academic.AcademicHistoryService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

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
}
