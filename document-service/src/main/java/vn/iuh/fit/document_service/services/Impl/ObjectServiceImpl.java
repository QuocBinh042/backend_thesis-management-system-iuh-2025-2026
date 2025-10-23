package vn.iuh.fit.document_service.services.Impl;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.object.response.ObjectUploadResponse;
import vn.iuh.fit.document_service.entity.Object;
import vn.iuh.fit.document_service.mappers.ObjectMapper;
import vn.iuh.fit.document_service.repository.ObjectRepository;
import vn.iuh.fit.document_service.services.ObjectService;
import vn.iuh.fit.document_service.utils.StorageService;

@Service
@RequiredArgsConstructor
@Slf4j
public class ObjectServiceImpl implements ObjectService {
    private final ObjectRepository objectRepository;
    private final StorageService storageService;
    private final ObjectMapper objectMapper;

    @Value("${minio.bucket}")
    private String bucketName;

    @Override
    public ObjectUploadResponse uploadFile(MultipartFile file) {
        try {
            byte[] fileBytes = file.getBytes();
            String objectHash = "sha256:" + DigestUtils.sha256Hex(fileBytes);

            var existing = objectRepository.findByObjectHash(objectHash);
            if (existing.isPresent()) {
                vn.iuh.fit.document_service.entity.Object existingObj = existing.get();
                existingObj.setRefCount(existingObj.getRefCount() + 1);
                vn.iuh.fit.document_service.entity.Object updated = objectRepository.save(existingObj);
                log.info("Reused existing object: {}", updated.getId());
                return objectMapper.toResponse(updated);
            }
            LocalDate today = LocalDate.now();
            String datePath = today.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String safeFilename = FilenameUtils.getName(file.getOriginalFilename())
                    .replaceAll("[^a-zA-Z0-9._-]", "_");

            String objectKey = String.format("%s/%s_%s",
                    datePath,
                    UUID.randomUUID(),
                    safeFilename);
            try (InputStream inputStream = file.getInputStream()) {
                storageService.uploadFile(bucketName, objectKey, inputStream, file.getContentType(), file.getSize());
            }

            vn.iuh.fit.document_service.entity.Object newObject = vn.iuh.fit.document_service.entity.Object.builder()
                    .minioBucket(bucketName)
                    .minioObjectKey(objectKey)
                    .objectHash(objectHash)
                    .sizeBytes(file.getSize())
                    .refCount(1)
                    .build();

            vn.iuh.fit.document_service.entity.Object saved = objectRepository.save(newObject);
            log.info("Uploaded new object: {} ({} bytes)", saved.getId(), saved.getSizeBytes());
            return objectMapper.toResponse(saved);

        } catch (Exception e) {
            log.error("Error uploading file: {}", e.getMessage(), e);
            throw new RuntimeException("Upload failed: " + e.getMessage());
        }
    }

    @Override
    public InputStream downloadFile(String objectId) {
        var obj = objectRepository.findById(UUID.fromString(objectId))
                .orElseThrow(() -> new RuntimeException("File not found with id: " + objectId));

        try {
            log.info("Downloading object [{}] from bucket [{}]", obj.getMinioObjectKey(), obj.getMinioBucket());
            return storageService.downloadFile(obj.getMinioBucket(), obj.getMinioObjectKey());
        } catch (Exception e) {
            log.error("Error downloading file {}: {}", objectId, e.getMessage(), e);
            throw new RuntimeException("Download failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Object getObjectMetadata(String objectId) {
        return objectRepository.findById(UUID.fromString(objectId))
                .orElseThrow(() -> new RuntimeException("File not found with id: " + objectId));
    }

}
