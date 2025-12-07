package vn.iuh.fit.document_service.services.Impl;

import java.io.InputStream;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.file.response.FileUploadResponse;
import vn.iuh.fit.document_service.entity.StudentSubmissionDocument;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.repository.StudentSubmissionDocumentRepository;
import vn.iuh.fit.document_service.services.FileUploadService;
import vn.iuh.fit.document_service.utils.StorageService;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadServiceImpl implements FileUploadService {

    private final StorageService storageService;
    private final StudentSubmissionDocumentRepository submissionDocumentRepository;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.access.endpoint}")
    private String minioEndpoint;

    @Override
    @Transactional
    public FileUploadResponse uploadSubmissionFile(UUID submissionDocumentId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File không được để trống");
        }

        StudentSubmissionDocument document = submissionDocumentRepository.findById(submissionDocumentId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hồ sơ với id: " + submissionDocumentId));

        try {
            String originalFileName = file.getOriginalFilename();
            if (originalFileName == null || originalFileName.trim().isEmpty()) {
                originalFileName = "file_" + System.currentTimeMillis();
            }

            String fileExtension = "";
            int lastDotIndex = originalFileName.lastIndexOf('.');
            if (lastDotIndex > 0) {
                fileExtension = originalFileName.substring(lastDotIndex);
            }

            String objectName = String.format("submissions/%s/%s_%s%s",
                    submissionDocumentId,
                    System.currentTimeMillis(),
                    UUID.randomUUID().toString().substring(0, 8),
                    fileExtension);

            String contentType = file.getContentType();
            if (contentType == null || contentType.isEmpty()) {
                contentType = "application/octet-stream";
            }

            long fileSize = file.getSize();

            // Xóa file cũ nếu có
            if (document.getFileUrl() != null && !document.getFileUrl().isEmpty()) {
                try {
                    String oldObjectName = extractObjectNameFromUrl(document.getFileUrl());
                    if (oldObjectName != null) {
                        storageService.deleteFile(bucketName, oldObjectName);
                    }
                } catch (Exception e) {
                    log.warn("Không thể xóa file cũ: {}", e.getMessage());
                }
            }

            storageService.uploadFile(bucketName, objectName, file.getInputStream(), contentType, fileSize);

            String fileUrl = String.format("%s/%s/%s", minioEndpoint, bucketName, objectName);

            document.setFileName(originalFileName);
            document.setFileUrl(fileUrl);
            submissionDocumentRepository.save(document);

            return FileUploadResponse.builder()
                    .fileId(null)
                    .studentDocumentId(submissionDocumentId)
                    .fileName(originalFileName)
                    .originalFileName(originalFileName)
                    .contentType(contentType)
                    .fileSize(fileSize)
                    .fileUrl(fileUrl)
                    .message("Upload file thành công")
                    .build();

        } catch (Exception e) {
            log.error("Lỗi khi upload file: {}", e.getMessage(), e);
            throw new RuntimeException("Lỗi khi upload file: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public InputStreamResource downloadSubmissionFile(UUID submissionDocumentId) {
        StudentSubmissionDocument document = submissionDocumentRepository.findById(submissionDocumentId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hồ sơ với id: " + submissionDocumentId));

        if (document.getFileUrl() == null || document.getFileUrl().isEmpty()) {
            throw new NotFoundException("Hồ sơ chưa có file đính kèm");
        }

        try {
            String objectName = extractObjectNameFromUrl(document.getFileUrl());
            if (objectName == null) {
                throw new NotFoundException("Không tìm thấy file");
            }

            InputStream inputStream = storageService.downloadFile(bucketName, objectName);
            return new InputStreamResource(inputStream);
        } catch (Exception e) {
            log.error("Lỗi khi download file: {}", e.getMessage(), e);
            throw new RuntimeException("Lỗi khi download file: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String getSubmissionFileUrl(UUID submissionDocumentId) {
        StudentSubmissionDocument document = submissionDocumentRepository.findById(submissionDocumentId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hồ sơ với id: " + submissionDocumentId));
        return document.getFileUrl();
    }

    private String extractObjectNameFromUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return null;
        }
        // URL format: http://minio:9000/bucket-name/object-name
        // Hoặc: minio:9000/bucket-name/object-name
        try {
            String[] parts = fileUrl.split("/");
            // Tìm bucket name trong URL
            int bucketIndex = -1;
            for (int i = 0; i < parts.length; i++) {
                if (parts[i].equals(bucketName)) {
                    bucketIndex = i;
                    break;
                }
            }
            if (bucketIndex >= 0 && bucketIndex < parts.length - 1) {
                StringBuilder objectName = new StringBuilder();
                for (int i = bucketIndex + 1; i < parts.length; i++) {
                    if (objectName.length() > 0) {
                        objectName.append("/");
                    }
                    objectName.append(parts[i]);
                }
                return objectName.toString();
            }
        } catch (Exception e) {
            log.warn("Không thể extract object name từ URL: {}", fileUrl);
        }
        return null;
    }
}









