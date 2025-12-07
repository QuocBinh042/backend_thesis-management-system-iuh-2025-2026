package vn.iuh.fit.document_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.file.response.FileUploadResponse;
import vn.iuh.fit.document_service.dtos.student_submission_document.request.StudentSubmissionDocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.student_submission_document.response.StudentSubmissionDocumentResponse;
import vn.iuh.fit.document_service.entity.StudentSubmissionDocument;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.repository.StudentSubmissionDocumentRepository;
import vn.iuh.fit.document_service.services.FileUploadService;
import vn.iuh.fit.document_service.services.StudentSubmissionDocumentService;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Slf4j
public class FileUploadController {

    private final FileUploadService fileUploadService;
    private final StudentSubmissionDocumentRepository submissionDocumentRepository;
    private final StudentSubmissionDocumentService studentSubmissionDocumentService;
    @PostMapping("/upload/submission/{submissionDocumentId}")
    public ResponseEntity<FileUploadResponse> uploadSubmissionFile(
            @PathVariable("submissionDocumentId") UUID submissionDocumentId,
            @RequestParam("file") MultipartFile file) {
        FileUploadResponse response = fileUploadService.uploadSubmissionFile(submissionDocumentId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/download/submission/{submissionDocumentId}")
    public ResponseEntity<InputStreamResource> downloadSubmissionFile(
            @PathVariable("submissionDocumentId") UUID submissionDocumentId) {
        InputStreamResource resource = fileUploadService.downloadSubmissionFile(submissionDocumentId);
        StudentSubmissionDocument submissionDoc = submissionDocumentRepository.findById(submissionDocumentId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hồ sơ với id: " + submissionDocumentId));
        
        String fileName = submissionDoc.getFileName() != null ? submissionDoc.getFileName() : "submission_file";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @GetMapping("/url/submission/{submissionDocumentId}")
    public ResponseEntity<String> getSubmissionFileUrl(@PathVariable("submissionDocumentId") UUID submissionDocumentId) {
        String url = fileUploadService.getSubmissionFileUrl(submissionDocumentId);
        if (url == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(url);
    }

    @PostMapping("/student-submission-documents")
    public ResponseEntity<StudentSubmissionDocumentResponse> createSubmissionDocument(
            @Valid @RequestBody StudentSubmissionDocumentCreateRequest request) {
        StudentSubmissionDocumentResponse response = studentSubmissionDocumentService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/student-submission-documents/{id}")
    public ResponseEntity<StudentSubmissionDocumentResponse> getSubmissionDocumentById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(studentSubmissionDocumentService.findById(id));
    }

    @GetMapping("/student-submission-documents/student/{studentId}")
    public ResponseEntity<List<StudentSubmissionDocumentResponse>> getSubmissionDocumentsByStudentId(
            @PathVariable("studentId") String studentId) {
        return ResponseEntity.ok(studentSubmissionDocumentService.findByStudentId(studentId));
    }

    @GetMapping("/student-submission-documents/ids")
    public ResponseEntity<List<StudentSubmissionDocumentResponse>> getSubmissionDocumentsByIds(
            @RequestParam("ids") List<UUID> ids) {
        return ResponseEntity.ok(studentSubmissionDocumentService.findByIds(ids));
    }
}

