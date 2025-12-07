package vn.iuh.fit.document_service.services.Impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {

    private final StorageService storageService;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.access.endpoint}")
    private String minioEndpoint;

    @Override
    @Transactional
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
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

            try (InputStream inputStream = file.getInputStream()) {
                storageService.uploadFile(bucketName, objectName, inputStream, contentType, file.getSize());
            }

            return String.format("%s/%s/%s", minioEndpoint, bucketName, objectName);
        } catch (Exception e) {
            log.error("Lỗi khi upload file: {}", e.getMessage(), e);
            throw new RuntimeException("Lỗi khi upload file: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public List<String> uploadFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return List.of();
        }
        return files.stream()
                .filter(file -> file != null && !file.isEmpty())
                .map(this::uploadFile)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public String uploadFile(byte[] data, String filename, String contentType) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("File data không được để trống");
        }

        try {
            String sanitizedFilename = sanitizeFilename(filename);
            String objectName = buildObjectName(sanitizedFilename);
            String mimeType = StringUtils.hasText(contentType) ? contentType : "application/octet-stream";

            try (InputStream inputStream = new ByteArrayInputStream(data)) {
                storageService.uploadFile(bucketName, objectName, inputStream, mimeType, data.length);
            }

            return String.format("%s/%s/%s", minioEndpoint, bucketName, objectName);
        } catch (Exception e) {
            log.error("Lỗi khi upload file: {}", e.getMessage(), e);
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

