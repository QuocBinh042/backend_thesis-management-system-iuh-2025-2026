package vn.iuh.fit.document_service.services.Impl;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import vn.iuh.fit.document_service.dtos.request.StudentDocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.request.StudentDocumentUpdateRequest;
import vn.iuh.fit.document_service.dtos.response.StudentDocumentResponse;
import vn.iuh.fit.document_service.entity.StudentDocument;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.MasterTrack;
import vn.iuh.fit.document_service.enums.TemplateType;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.exceptions.ValidationException;
import vn.iuh.fit.document_service.repository.StudentDocumentRepository;
import vn.iuh.fit.document_service.services.StudentDocumentService;
import vn.iuh.fit.document_service.utils.StorageService;

@Service
@RequiredArgsConstructor
@Log4j2
public class StudentDocumentServiceImpl implements StudentDocumentService {

    private final StudentDocumentRepository studentDocumentRepository;
    private final StorageService storageService;
    private final ObjectMapper objectMapper;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.access.endpoint}")
    private String minioEndpoint;

    @Override
    @Transactional
    public StudentDocumentResponse create(String metadataJson, MultipartFile file) {
        log.info("[CREATE] Creating student document");
        StudentDocumentCreateRequest request;
        try {
            request = objectMapper.readValue(metadataJson, StudentDocumentCreateRequest.class);
            log.info("[CREATE] title={}, templateType={}, degreeLevel={}, masterTrack={}",
                    request.getTitle(), request.getTemplateType(), request.getDegreeLevel(), request.getMasterTrack());
        } catch (JsonProcessingException e) {
            log.error("[CREATE] json_parse_error error={}", e.getMessage());
            throw new ValidationException("Dữ liệu không hợp lệ");
        }

        if (file == null || file.isEmpty()) {
            log.error("[CREATE] file_is_required");
            throw new ValidationException("File biểu mẫu là bắt buộc");
        }

        StudentDocument document = StudentDocument.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .templateType(request.getTemplateType())
                .degreeLevel(request.getDegreeLevel())
                .cohortIds(request.getCohortIds())
                .masterTrack(request.getMasterTrack())
                .status(request.getStatus() != null ? request.getStatus() : true)
                .build();

        uploadFile(document, file);

        StudentDocument saved = studentDocumentRepository.save(document);
        log.info("[CREATE] success id={}", saved.getId());
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public StudentDocumentResponse update(UUID id, String metadataJson, MultipartFile file) {
        log.info("[UPDATE] id={}", id);
        StudentDocumentUpdateRequest request;
        try {
            request = objectMapper.readValue(metadataJson, StudentDocumentUpdateRequest.class);
            log.info("[UPDATE] title={}, templateType={}, degreeLevel={}",
                    request.getTitle(), request.getTemplateType(), request.getDegreeLevel());
        } catch (JsonProcessingException e) {
            log.error("[UPDATE] json_parse_error id={}, error={}", id, e.getMessage());
            throw new ValidationException("Dữ liệu không hợp lệ");
        }
        StudentDocument document = studentDocumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[UPDATE] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy document với id: " + id);
                });

        if (StringUtils.hasText(request.getTitle())) {
            document.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            document.setDescription(request.getDescription());
        }
        if (request.getTemplateType() != null) {
            document.setTemplateType(request.getTemplateType());
        }
        if (request.getDegreeLevel() != null) {
            document.setDegreeLevel(request.getDegreeLevel());
        }
        if (request.getCohortIds() != null) {
            document.setCohortIds(request.getCohortIds());
        }
        if (request.getMasterTrack() != null) {
            document.setMasterTrack(request.getMasterTrack());
        }
        if (request.getStatus() != null) {
            document.setStatus(request.getStatus());
        }

        if (file != null && !file.isEmpty()) {
            if (StringUtils.hasText(document.getObjectName())) {
                try {
                    storageService.deleteFile(document.getBucketName(), document.getObjectName());
                } catch (Exception e) {
                    log.warn("Không thể xóa file cũ: {}", e.getMessage());
                }
            }
            uploadFile(document, file);
        }

        StudentDocument saved = studentDocumentRepository.save(document);
        StudentDocumentResponse response = mapToResponse(saved);
        log.info("[UPDATE] success id={}", response.getId());
        return response;
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("[DELETE] id={}", id);
        StudentDocument document = studentDocumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[DELETE] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy document với id: " + id);
                });

        if (StringUtils.hasText(document.getObjectName())) {
            try {
                storageService.deleteFile(document.getBucketName(), document.getObjectName());
            } catch (Exception e) {
                log.warn("[DELETE] minio_delete_failed id={}, error={}", id, e.getMessage());
            }
        }

        studentDocumentRepository.delete(document);
        log.info("[DELETE] success id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDocumentResponse findById(UUID id) {
        log.info("[FIND-BY-ID] id={}", id);
        StudentDocument document = studentDocumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[FIND-BY-ID] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy document với id: " + id);
                });
        StudentDocumentResponse response = mapToResponse(document);
        log.info("[FIND-BY-ID] success id={}", id);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDocumentResponse> findAll() {
        log.info("[FIND-ALL] Finding all student documents");
        List<StudentDocumentResponse> responses = studentDocumentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("[FIND-ALL] success count={}", responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDocumentResponse> findByTemplateType(TemplateType templateType) {
        log.info("[FIND-BY-TYPE] templateType={}", templateType);
        List<StudentDocumentResponse> responses = studentDocumentRepository.findByTemplateType(templateType).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("[FIND-BY-TYPE] success templateType={}, count={}", templateType, responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDocumentResponse> findByDegreeLevel(DegreeLevel degreeLevel) {
        log.info("[FIND-BY-DEGREE-LEVEL] degreeLevel={}", degreeLevel);
        List<StudentDocumentResponse> responses = studentDocumentRepository.findByDegreeLevel(degreeLevel).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("[FIND-BY-DEGREE-LEVEL] success degreeLevel={}, count={}", degreeLevel, responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDocumentResponse> findByDegreeLevelAndMasterTrack(DegreeLevel degreeLevel, MasterTrack masterTrack) {
        log.info("[FIND-BY-DEGREE-LEVEL-AND-TRACK] degreeLevel={}, masterTrack={}", degreeLevel, masterTrack);
        List<StudentDocumentResponse> responses = studentDocumentRepository.findByDegreeLevelAndMasterTrack(degreeLevel, masterTrack).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("[FIND-BY-DEGREE-LEVEL-AND-TRACK] success degreeLevel={}, masterTrack={}, count={}", 
                degreeLevel, masterTrack, responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDocumentResponse> findByTemplateTypeAndDegreeLevel(TemplateType templateType, DegreeLevel degreeLevel) {
        log.info("[FIND-BY-TYPE-AND-DEGREE] templateType={}, degreeLevel={}", templateType, degreeLevel);
        List<StudentDocumentResponse> responses = studentDocumentRepository.findByTemplateTypeAndDegreeLevel(templateType, degreeLevel).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("[FIND-BY-TYPE-AND-DEGREE] success templateType={}, degreeLevel={}, count={}", 
                templateType, degreeLevel, responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadFile(UUID id) {
        log.info("[DOWNLOAD-FILE] id={}", id);
        StudentDocument document = studentDocumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[DOWNLOAD-FILE] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy document với id: " + id);
                });

        if (!StringUtils.hasText(document.getObjectName())) {
            log.warn("[DOWNLOAD-FILE] no_file id={}", id);
            throw new NotFoundException("Document không có file đính kèm");
        }

        try {
            InputStream stream = storageService.downloadFile(document.getBucketName(), document.getObjectName());
            byte[] data = stream.readAllBytes();
            log.info("[DOWNLOAD-FILE] success id={}, size={}", id, data.length);
            return data;
        } catch (Exception e) {
            log.error("[DOWNLOAD-FILE] failed id={}, error={}", id, e.getMessage());
            throw new NotFoundException("Không thể tải file document");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] previewFile(UUID id) {
        log.info("[PREVIEW-FILE] id={}", id);
        byte[] data = downloadFile(id);
        log.info("[PREVIEW-FILE] success id={}", id);
        return data;
    }

    @Override
    @Transactional(readOnly = true)
    public String getContentType(UUID id) {
        log.info("[GET-CONTENT-TYPE] id={}", id);
        StudentDocument document = studentDocumentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[GET-CONTENT-TYPE] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy document với id: " + id);
                });
        String contentType = document.getContentType() != null 
                ? document.getContentType() 
                : "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        log.info("[GET-CONTENT-TYPE] success id={}, contentType={}", id, contentType);
        return contentType;
    }

    private void uploadFile(StudentDocument document, MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            String sanitizedFilename = sanitizeFilename(originalFilename);
            String objectName = buildObjectName(sanitizedFilename);
            log.info("[UPLOAD-FILE] fileName={}, objectName={}, size={}", originalFilename, objectName, file.getSize());

            try (InputStream inputStream = file.getInputStream()) {
                storageService.uploadFile(bucketName, objectName, inputStream, file.getContentType(), file.getSize());
            }

            String fileUrl = String.format("%s/%s/%s", minioEndpoint, bucketName, objectName);

            document.setFileName(originalFilename);
            document.setFileUrl(fileUrl);
            document.setBucketName(bucketName);
            document.setObjectName(objectName);
            document.setContentType(file.getContentType());
            document.setFileSize(file.getSize());
            log.info("[UPLOAD-FILE] success fileName={}, fileUrl={}", originalFilename, fileUrl);
        } catch (Exception e) {
            log.error("[UPLOAD-FILE] failed fileName={}, error={}", file.getOriginalFilename(), e.getMessage());
            throw new ValidationException("Không thể upload file document");
        }
    }

    private String buildObjectName(String filename) {
        return "student-documents/%s/%s".formatted(UUID.randomUUID(), filename);
    }

    private String sanitizeFilename(String filename) {
        if (!StringUtils.hasText(filename)) {
            return "document-%s.docx".formatted(UUID.randomUUID());
        }
        return filename.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private StudentDocumentResponse mapToResponse(StudentDocument document) {
        return StudentDocumentResponse.builder()
                .id(document.getId())
                .title(document.getTitle())
                .description(document.getDescription())
                .templateType(document.getTemplateType())
                .fileName(document.getFileName())
                .fileUrl(document.getFileUrl())
                .createdAt(document.getCreatedAt())
                .status(document.getStatus())
                .degreeLevel(document.getDegreeLevel())
                .cohortIds(document.getCohortIds())
                .masterTrack(document.getMasterTrack())
                .build();
    }
}

