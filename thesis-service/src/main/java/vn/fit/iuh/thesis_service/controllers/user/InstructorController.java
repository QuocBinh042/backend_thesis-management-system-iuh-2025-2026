package vn.fit.iuh.thesis_service.controllers.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorStudentResponse;
import vn.fit.iuh.thesis_service.services.UserTransformationService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/instructors")
@RequiredArgsConstructor
public class InstructorController {
    private final UserTransformationService userTransformationService;

    @GetMapping("/{instructorId}/students")
    public ResponseEntity<List<InstructorStudentResponse>> getInstructorStudents(
            @PathVariable("instructorId") String instructorId) {
        log.info("[GET-INSTRUCTOR-STUDENTS] Getting students for instructorId={}", instructorId);
        List<InstructorStudentResponse> students = userTransformationService.getStudentsByInstructorId(instructorId);
        return ResponseEntity.ok(students);
    }
}

