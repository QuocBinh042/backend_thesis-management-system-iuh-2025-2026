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
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.document_template.request.DocumentTemplateCreateRequest;
import vn.iuh.fit.document_service.dtos.document_template.request.DocumentTemplateUpdateRequest;
import vn.iuh.fit.document_service.dtos.document_template.response.DocumentTemplateResponse;
import vn.iuh.fit.document_service.entity.DocumentTemplate;
import vn.iuh.fit.document_service.enums.CommitteeType;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.TemplateType;
import vn.iuh.fit.document_service.exceptions.ConflictException;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.exceptions.ValidationException;
import vn.iuh.fit.document_service.repository.DocumentTemplateRepository;
import vn.iuh.fit.document_service.services.DocumentTemplateService;
import vn.iuh.fit.document_service.utils.StorageService;

@Service
@RequiredArgsConstructor
@Slf4j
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
        DocumentTemplateCreateRequest request;
        try {
            request = objectMapper.readValue(metadataJson, DocumentTemplateCreateRequest.class);
        } catch (JsonProcessingException e) {
            log.error("Error parsing JSON when creating document template: {}", e.getMessage());
            throw new ValidationException("Dữ liệu không hợp lệ");
        }
        if (request.getCommitteeType() != null) {
                if (documentTemplateRepository.existsByTemplateTypeAndCommitteeTypeAndDegreeLevel(
                        request.getTemplateType(), request.getCommitteeType(), request.getDegreeLevel())) {
                    throw new ConflictException("Template cho loại này đã tồn tại");
                }
            } else {
                if (documentTemplateRepository.existsByTemplateTypeAndDegreeLevelAndCommitteeTypeIsNull(
                        request.getTemplateType(), request.getDegreeLevel())) {
                    throw new ConflictException("Template cho loại này đã tồn tại");
                }
            }

        DocumentTemplate template = DocumentTemplate.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .templateType(request.getTemplateType())
                .committeeType(request.getCommitteeType())
                .degreeLevel(request.getDegreeLevel())
                .cohortIds(request.getCohortIds())
                .masterTrack(request.getMasterTrack())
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
        DocumentTemplateUpdateRequest request;
        try {
            request = objectMapper.readValue(metadataJson, DocumentTemplateUpdateRequest.class);
        } catch (JsonProcessingException e) {
            log.error("Error parsing JSON when updating document template: {}", e.getMessage());
            throw new ValidationException("Dữ liệu không hợp lệ");
        }
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy template với id: " + id));

        if (StringUtils.hasText(request.getTitle())) {
            template.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            template.setDescription(request.getDescription());
        }
        if (request.getTemplateType() != null) {
            template.setTemplateType(request.getTemplateType());
        }
        if (request.getCommitteeType() != null) {
            template.setCommitteeType(request.getCommitteeType());
        }
        if (request.getDegreeLevel() != null) {
            template.setDegreeLevel(request.getDegreeLevel());
        }
        if (request.getCohortIds() != null) {
            template.setCohortIds(request.getCohortIds());
        }
        if (request.getMasterTrack() != null) {
            template.setMasterTrack(request.getMasterTrack());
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
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy template với id: " + id));

        if (StringUtils.hasText(template.getObjectName())) {
            try {
                storageService.deleteFile(template.getBucketName(), template.getObjectName());
            } catch (Exception e) {
                log.warn("Không thể xóa file từ MinIO: {}", e.getMessage());
            }
        }

        documentTemplateRepository.delete(template);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentTemplateResponse findById(UUID id) {
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy template với id: " + id));
        return mapToResponse(template);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTemplateResponse> findAll() {
        return documentTemplateRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTemplateResponse> findByTemplateType(TemplateType templateType) {
        return documentTemplateRepository.findAllByTemplateType(templateType).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTemplateResponse> findByFilters(TemplateType templateType, CommitteeType committeeType, DegreeLevel degreeLevel, String cohortId) {
        return documentTemplateRepository.findAllByFilters(templateType, committeeType, degreeLevel, cohortId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentTemplateResponse findByCommitteeType(CommitteeType committeeType) {
        return documentTemplateRepository.findByCommitteeType(committeeType)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentTemplateResponse findByCommitteeTypeAndDegreeLevel(CommitteeType committeeType, DegreeLevel degreeLevel) {
        return documentTemplateRepository.findByCommitteeTypeAndDegreeLevel(committeeType, degreeLevel)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentTemplateResponse findByTemplateTypeAndDegreeLevel(TemplateType templateType, DegreeLevel degreeLevel) {
        return documentTemplateRepository.findByTemplateTypeAndDegreeLevel(templateType, degreeLevel)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadFile(UUID id) {
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy template với id: " + id));

        if (!StringUtils.hasText(template.getObjectName())) {
            throw new NotFoundException("Template không có file đính kèm");
        }

        try {
            InputStream stream = storageService.downloadFile(template.getBucketName(), template.getObjectName());
            return stream.readAllBytes();
        } catch (Exception e) {
            log.error("Lỗi khi tải file template {}: {}", id, e.getMessage());
            throw new NotFoundException("Không thể tải file template");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] previewFile(UUID id) {
        return downloadFile(id);
    }

    @Override
    @Transactional(readOnly = true)
    public String getContentType(UUID id) {
        DocumentTemplate template = documentTemplateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy template với id: " + id));
        return template.getContentType() != null 
                ? template.getContentType() 
                : "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    }

    private void uploadFile(DocumentTemplate template, MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            String sanitizedFilename = sanitizeFilename(originalFilename);
            String objectName = buildObjectName(template.getTemplateType(), sanitizedFilename);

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
        } catch (Exception e) {
            log.error("Lỗi khi upload file template: {}", e.getMessage());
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
                .committeeType(template.getCommitteeType())
                .degreeLevel(template.getDegreeLevel())
                .cohortIds(template.getCohortIds())
                .masterTrack(template.getMasterTrack())
                .fileName(template.getFileName())
                .fileUrl(template.getFileUrl())
                .build();
    }
}

