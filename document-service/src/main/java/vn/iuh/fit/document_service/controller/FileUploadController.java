package vn.iuh.fit.document_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import vn.iuh.fit.document_service.repository.DocumentFileRepository;
import vn.iuh.fit.document_service.repository.StudentSubmissionDocumentRepository;
import vn.iuh.fit.document_service.services.FileUploadService;
import vn.iuh.fit.document_service.services.StudentSubmissionDocumentService;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Slf4j
public class FileUploadController {

    private final FileUploadService fileUploadService;
    private final DocumentFileRepository documentFileRepository;
    private final StudentSubmissionDocumentRepository submissionDocumentRepository;
    private final StudentSubmissionDocumentService studentSubmissionDocumentService;

    @PostMapping("/upload/{studentDocumentId}")
    public ResponseEntity<FileUploadResponse> uploadFile(
            @PathVariable("studentDocumentId") UUID studentDocumentId,
            @RequestParam("file") MultipartFile file) {
        FileUploadResponse response = fileUploadService.uploadFile(studentDocumentId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<InputStreamResource> downloadFile(@PathVariable("fileId") UUID fileId) {
        var documentFile = documentFileRepository.findById(fileId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy file với id: " + fileId));
        InputStreamResource resource = fileUploadService.downloadFile(fileId);
        
        MediaType mediaType = MediaType.parseMediaType(documentFile.getContentType());
        if (mediaType == null) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + documentFile.getOriginalFileName() + "\"")
                .contentType(mediaType)
                .body(resource);
    }

    @GetMapping("/download/document/{studentDocumentId}")
    public ResponseEntity<InputStreamResource> downloadFileByDocumentId(
            @PathVariable("studentDocumentId") UUID studentDocumentId) {
        var documentFile = documentFileRepository.findByStudentDocumentId(studentDocumentId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy file cho tài liệu với id: " + studentDocumentId));
        InputStreamResource resource = fileUploadService.downloadFileByDocumentId(studentDocumentId);
        
        MediaType mediaType = MediaType.parseMediaType(documentFile.getContentType());
        if (mediaType == null) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + documentFile.getOriginalFileName() + "\"")
                .contentType(mediaType)
                .body(resource);
    }

    @GetMapping("/preview/{fileId}")
    public ResponseEntity<InputStreamResource> previewFile(@PathVariable("fileId") UUID fileId) {
        var documentFile = documentFileRepository.findById(fileId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy file với id: " + fileId));
        InputStreamResource resource = fileUploadService.downloadFile(fileId);
        
        MediaType mediaType = MediaType.parseMediaType(documentFile.getContentType());
        if (mediaType == null) {
            mediaType = MediaType.APPLICATION_PDF;
        }
        
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + documentFile.getOriginalFileName() + "\"")
                .body(resource);
    }

    @GetMapping("/preview/document/{studentDocumentId}")
    public ResponseEntity<InputStreamResource> previewFileByDocumentId(
            @PathVariable("studentDocumentId") UUID studentDocumentId) {
        var documentFile = documentFileRepository.findByStudentDocumentId(studentDocumentId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy file cho tài liệu với id: " + studentDocumentId));
        InputStreamResource resource = fileUploadService.downloadFileByDocumentId(studentDocumentId);
        
        MediaType mediaType = MediaType.parseMediaType(documentFile.getContentType());
        if (mediaType == null) {
            mediaType = MediaType.APPLICATION_PDF;
        }
        
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + documentFile.getOriginalFileName() + "\"")
                .body(resource);
    }

    @GetMapping("/url/{fileId}")
    public ResponseEntity<String> getFileUrl(@PathVariable("fileId") UUID fileId) {
        String url = fileUploadService.getFileUrl(fileId);
        return ResponseEntity.ok(url);
    }

    @GetMapping("/url/document/{studentDocumentId}")
    public ResponseEntity<String> getFileUrlByDocumentId(@PathVariable("studentDocumentId") UUID studentDocumentId) {
        String url = fileUploadService.getFileUrlByDocumentId(studentDocumentId);
        if (url == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(url);
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> deleteFile(@PathVariable("fileId") UUID fileId) {
        fileUploadService.deleteFile(fileId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/document/{studentDocumentId}")
    public ResponseEntity<Void> deleteFileByDocumentId(@PathVariable("studentDocumentId") UUID studentDocumentId) {
        fileUploadService.deleteFileByDocumentId(studentDocumentId);
        return ResponseEntity.noContent().build();
    }

    // Endpoints cho StudentSubmissionDocument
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

