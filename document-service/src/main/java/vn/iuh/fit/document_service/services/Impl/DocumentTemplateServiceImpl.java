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
import vn.iuh.fit.document_service.dtos.request.DocumentTemplateCreateRequest;
import vn.iuh.fit.document_service.dtos.request.DocumentTemplateUpdateRequest;
import vn.iuh.fit.document_service.dtos.response.DocumentTemplateResponse;
import vn.iuh.fit.document_service.entity.DocumentTemplate;
import vn.iuh.fit.document_service.enums.TemplateType;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.exceptions.ValidationException;
import vn.iuh.fit.document_service.repository.DocumentTemplateRepository;
import vn.iuh.fit.document_service.services.DocumentTemplateService;
import vn.iuh.fit.document_service.utils.StorageService;

@Service
@RequiredArgsConstructor
@Log4j2
public class DocumentTemplateServiceImpl implements DocumentTemplateService {

    private final DocumentTemplateRepository documentTemplateRepository;
    private final StorageService storageService;
    private final ObjectMapper objectMapper;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.access.endpoint}")
    private String minioEndpoint;

    @Override
    @Transactional
    public DocumentTemplateResponse create(String metadataJson, MultipartFile file) {
        log.info("[CREATE] Creating document template");
        DocumentTemplateCreateRequest request;
        try {
            request = objectMapper.readValue(metadataJson, DocumentTemplateCreateRequest.class);
            log.info("[CREATE] title={}, templateType={}",
                    request.getTitle(), request.getTemplateType());
        } catch (JsonProcessingException e) {
            log.error("[CREATE] json_parse_error error={}", e.getMessage());
            throw new ValidationException("Dữ liệu không hợp lệ");
        }

        DocumentTemplate template = DocumentTemplate.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .templateType(request.getTemplateType())
                .status(true)
                .build();

        if (file != null && !file.isEmpty()) {
            uploadFile(template, file);
        }

        DocumentTemplate saved = documentTemplateRepository.save(template);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public DocumentTemplateResponse update(UUID id, String metadataJson, MultipartFile file) {
        log.info("[UPDATE] id={}", id);
        DocumentTemplateUpdateRequest request;
        try {
            request = objectMapper.readValue(metadataJson, DocumentTemplateUpdateRequest.class);
            log.info("[UPDATE] title={}, templateType={}",
                    request.getTitle(), request.getTemplateType());
        } catch (JsonProcessingException e) {
            log.error("[UPDATE] json_parse_error id={}, error={}", id, e.getMessage());
            throw new ValidationException("Dữ liệu không hợp lệ");
        }
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[UPDATE] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy template với id: " + id);
                });

        if (StringUtils.hasText(request.getTitle())) {
            template.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            template.setDescription(request.getDescription());
        }
        if (request.getTemplateType() != null) {
            template.setTemplateType(request.getTemplateType());
        }
        if (request.getStatus() != null) {
            template.setStatus(request.getStatus());
        }

        if (file != null && !file.isEmpty()) {
            if (StringUtils.hasText(template.getObjectName())) {
                try {
                    storageService.deleteFile(template.getBucketName(), template.getObjectName());
                } catch (Exception e) {
                    log.warn("Không thể xóa file cũ: {}", e.getMessage());
                }
            }
            uploadFile(template, file);
        }

        DocumentTemplate saved = documentTemplateRepository.save(template);
        DocumentTemplateResponse response = mapToResponse(saved);
        log.info("[UPDATE] success id={}", response.getId());
        return response;
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("[DELETE] id={}", id);
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[DELETE] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy template với id: " + id);
                });

        if (StringUtils.hasText(template.getObjectName())) {
            try {
                storageService.deleteFile(template.getBucketName(), template.getObjectName());
            } catch (Exception e) {
                log.warn("[DELETE] minio_delete_failed id={}, error={}", id, e.getMessage());
            }
        }

        documentTemplateRepository.delete(template);
        log.info("[DELETE] success id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentTemplateResponse findById(UUID id) {
        log.info("[FIND-BY-ID] id={}", id);
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[FIND-BY-ID] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy template với id: " + id);
                });
        DocumentTemplateResponse response = mapToResponse(template);
        log.info("[FIND-BY-ID] success id={}", id);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTemplateResponse> findAll() {
        log.info("[FIND-ALL] Finding all document templates");
        List<DocumentTemplateResponse> responses = documentTemplateRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("[FIND-ALL] success count={}", responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTemplateResponse> findByTemplateType(TemplateType templateType) {
        log.info("[FIND-BY-TYPE] templateType={}", templateType);
        List<DocumentTemplateResponse> responses = documentTemplateRepository.findAllByTemplateType(templateType).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("[FIND-BY-TYPE] success templateType={}, count={}", templateType, responses.size());
        return responses;
    }


    @Override
    @Transactional(readOnly = true)
    public byte[] downloadFile(UUID id) {
        log.info("[DOWNLOAD-FILE] id={}", id);
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[DOWNLOAD-FILE] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy template với id: " + id);
                });

        if (!StringUtils.hasText(template.getObjectName())) {
            log.warn("[DOWNLOAD-FILE] no_file id={}", id);
            throw new NotFoundException("Template không có file đính kèm");
        }

        try {
            InputStream stream = storageService.downloadFile(template.getBucketName(), template.getObjectName());
            byte[] data = stream.readAllBytes();
            log.info("[DOWNLOAD-FILE] success id={}, size={}", id, data.length);
            return data;
        } catch (Exception e) {
            log.error("[DOWNLOAD-FILE] failed id={}, error={}", id, e.getMessage());
            throw new NotFoundException("Không thể tải file template");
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
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[GET-CONTENT-TYPE] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy template với id: " + id);
                });
        String contentType = template.getContentType() != null 
                ? template.getContentType() 
                : "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        log.info("[GET-CONTENT-TYPE] success id={}, contentType={}", id, contentType);
        return contentType;
    }


    private void uploadFile(DocumentTemplate template, MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            String sanitizedFilename = sanitizeFilename(originalFilename);
            String objectName = buildObjectName(template.getTemplateType(), sanitizedFilename);
            log.info("[UPLOAD-FILE] fileName={}, objectName={}, size={}", originalFilename, objectName, file.getSize());

            try (InputStream inputStream = file.getInputStream()) {
                storageService.uploadFile(bucketName, objectName, inputStream, file.getContentType(), file.getSize());
            }

            String fileUrl = String.format("%s/%s/%s", minioEndpoint, bucketName, objectName);

            template.setFileName(originalFilename);
            template.setFileUrl(fileUrl);
            template.setBucketName(bucketName);
            template.setObjectName(objectName);
            template.setContentType(file.getContentType());
            template.setFileSize(file.getSize());
            log.info("[UPLOAD-FILE] success fileName={}, fileUrl={}", originalFilename, fileUrl);
        } catch (Exception e) {
            log.error("[UPLOAD-FILE] failed fileName={}, error={}", file.getOriginalFilename(), e.getMessage());
            throw new ValidationException("Không thể upload file template");
        }
    }

    private String buildObjectName(TemplateType templateType, String filename) {
        String folder = templateType != null ? templateType.name().toLowerCase() : "general";
        return "templates/%s/%s/%s".formatted(folder, UUID.randomUUID(), filename);
    }

    private String sanitizeFilename(String filename) {
        if (!StringUtils.hasText(filename)) {
            return "template-%s.docx".formatted(UUID.randomUUID());
        }
        return filename.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private DocumentTemplateResponse mapToResponse(DocumentTemplate template) {
        return DocumentTemplateResponse.builder()
                .id(template.getId())
                .title(template.getTitle())
                .description(template.getDescription())
                .templateType(template.getTemplateType())
                .fileName(template.getFileName())
                .fileUrl(template.getFileUrl())
                .createdAt(template.getCreatedAt())
                .status(template.getStatus())
                .build();
    }
}

