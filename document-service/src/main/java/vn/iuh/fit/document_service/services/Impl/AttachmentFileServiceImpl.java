package vn.iuh.fit.document_service.services.Impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import vn.iuh.fit.document_service.dtos.attachment.AttachmentUploadRequest;
import vn.iuh.fit.document_service.dtos.attachment.AttachmentUploadResponse;
import vn.iuh.fit.document_service.entity.AttachmentFile;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.repository.AttachmentFileRepository;
import vn.iuh.fit.document_service.services.AttachmentFileService;
import vn.iuh.fit.document_service.utils.StorageService;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentFileServiceImpl implements AttachmentFileService {

    private final StorageService storageService;
    private final AttachmentFileRepository attachmentFileRepository;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.access.endpoint}")
    private String minioEndpoint;

    @Override
    @Transactional
    public List<AttachmentUploadResponse> uploadAttachments(List<AttachmentUploadRequest> requests) {
        if (CollectionUtils.isEmpty(requests)) {
            return List.of();
        }
        return requests.stream()
                .map(this::saveAttachment)
                .collect(Collectors.toList());
    }

    private AttachmentUploadResponse saveAttachment(AttachmentUploadRequest request) {
        try {
            byte[] data = request.getData();
            if (data == null || data.length == 0) {
                throw new IllegalArgumentException("Attachment data is required");
            }
            String filename = sanitizeFilename(request.getFilename());
            String mimeType = StringUtils.hasText(request.getMimeType())
                    ? request.getMimeType()
                    : "application/octet-stream";

            String objectName = buildObjectName(filename);
            try (InputStream inputStream = new ByteArrayInputStream(data)) {
                storageService.uploadFile(bucketName, objectName, inputStream, mimeType, data.length);
            }

            String fileUrl = String.format("%s/%s/%s", minioEndpoint, bucketName, objectName);
            AttachmentFile entity = AttachmentFile.builder()
                    .originalFileName(filename)
                    .contentType(mimeType)
                    .fileSize((long) data.length)
                    .bucketName(bucketName)
                    .objectName(objectName)
                    .fileUrl(fileUrl)
                    .build();
            AttachmentFile saved = attachmentFileRepository.save(entity);
            return mapToResponse(saved);
        } catch (Exception ex) {
            log.error("Failed to store attachment {}", request.getFilename(), ex);
            throw new RuntimeException("Không thể lưu tệp đính kèm: " + request.getFilename(), ex);
        }
    }

    private String buildObjectName(String filename) {
        return "attachments/%s/%s".formatted(UUID.randomUUID(), filename);
    }

    private String sanitizeFilename(String filename) {
        if (!StringUtils.hasText(filename)) {
            return "attachment-%s".formatted(UUID.randomUUID());
        }
        return filename.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    @Override
    @Transactional(readOnly = true)
    public AttachmentUploadResponse findById(UUID id) {
        AttachmentFile file = attachmentFileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy file đính kèm với id: " + id));
        return mapToResponse(file);
    }

    @Override
    @Transactional(readOnly = true)
    public AttachmentDownloadResult download(UUID id) {
        AttachmentFile file = attachmentFileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy file đính kèm với id: " + id));
        try {
            InputStream stream = storageService.downloadFile(file.getBucketName(), file.getObjectName());
            return new AttachmentDownloadResult(mapToResponse(file), new InputStreamResource(stream));
        } catch (Exception ex) {
            log.error("Failed to download attachment {}", id, ex);
            throw new RuntimeException("Không thể tải file đính kèm", ex);
        }
    }

    private AttachmentUploadResponse mapToResponse(AttachmentFile file) {
        return AttachmentUploadResponse.builder()
                .id(file.getId())
                .filename(file.getOriginalFileName())
                .mimeType(file.getContentType())
                .fileSize(file.getFileSize())
                .fileUrl(file.getFileUrl())
                .build();
    }
}
