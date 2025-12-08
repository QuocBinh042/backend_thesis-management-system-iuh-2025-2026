package vn.iuh.fit.document_service.services.Impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import vn.iuh.fit.document_service.services.FileStorageService;
import vn.iuh.fit.document_service.utils.StorageService;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
public class FileStorageServiceImpl implements FileStorageService {

    private final StorageService storageService;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.access.endpoint}")
    private String minioEndpoint;

    @Override
    @Transactional
    public String uploadFile(MultipartFile file) {
        log.info("[UPLOAD-FILE] fileName={}, size={}", file != null ? file.getOriginalFilename() : null, file != null ? file.getSize() : 0);
        if (file == null || file.isEmpty()) {
            log.warn("[UPLOAD-FILE] empty_file");
            throw new IllegalArgumentException("File không được để trống");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            if (!StringUtils.hasText(originalFilename)) {
                originalFilename = "file_" + System.currentTimeMillis();
            }

            String sanitizedFilename = sanitizeFilename(originalFilename);
            String objectName = buildObjectName(sanitizedFilename);
            String contentType = file.getContentType();
            if (!StringUtils.hasText(contentType)) {
                contentType = "application/octet-stream";
            }

            log.info("[UPLOAD-FILE] objectName={}, contentType={}", objectName, contentType);
            try (InputStream inputStream = file.getInputStream()) {
                storageService.uploadFile(bucketName, objectName, inputStream, contentType, file.getSize());
            }

            String fileUrl = String.format("%s/%s/%s", minioEndpoint, bucketName, objectName);
            log.info("[UPLOAD-FILE] success fileUrl={}", fileUrl);
            return fileUrl;
        } catch (Exception e) {
            log.error("[UPLOAD-FILE] failed fileName={}, error={}", file.getOriginalFilename(), e.getMessage());
            throw new RuntimeException("Lỗi khi upload file: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public List<String> uploadFiles(List<MultipartFile> files) {
        log.info("[UPLOAD-FILES] filesCount={}", files != null ? files.size() : 0);
        if (files == null || files.isEmpty()) {
            log.info("[UPLOAD-FILES] empty");
            return List.of();
        }
        List<String> fileUrls = files.stream()
                .filter(file -> file != null && !file.isEmpty())
                .map(this::uploadFile)
                .collect(Collectors.toList());
        log.info("[UPLOAD-FILES] success filesCount={}, uploadedCount={}", files.size(), fileUrls.size());
        return fileUrls;
    }

    @Override
    @Transactional
    public String uploadFile(byte[] data, String filename, String contentType) {
        log.info("[UPLOAD-FILE-BYTE] fileName={}, size={}, contentType={}", filename, data != null ? data.length : 0, contentType);
        if (data == null || data.length == 0) {
            log.warn("[UPLOAD-FILE-BYTE] empty_data fileName={}", filename);
            throw new IllegalArgumentException("File data không được để trống");
        }

        try {
            String sanitizedFilename = sanitizeFilename(filename);
            String objectName = buildObjectName(sanitizedFilename);
            String mimeType = StringUtils.hasText(contentType) ? contentType : "application/octet-stream";

            log.info("[UPLOAD-FILE-BYTE] objectName={}, mimeType={}", objectName, mimeType);
            try (InputStream inputStream = new ByteArrayInputStream(data)) {
                storageService.uploadFile(bucketName, objectName, inputStream, mimeType, data.length);
            }

            String fileUrl = String.format("%s/%s/%s", minioEndpoint, bucketName, objectName);
            log.info("[UPLOAD-FILE-BYTE] success fileName={}, fileUrl={}", filename, fileUrl);
            return fileUrl;
        } catch (Exception e) {
            log.error("[UPLOAD-FILE-BYTE] failed fileName={}, error={}", filename, e.getMessage());
            throw new RuntimeException("Lỗi khi upload file: " + e.getMessage(), e);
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
}

