package vn.iuh.fit.document_service.controller;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.object.response.ObjectUploadResponse;
import vn.iuh.fit.document_service.services.ObjectService;

@RestController
@RequestMapping("/api/v1/objects")
@RequiredArgsConstructor
@Slf4j
public class ObjectController {
    private final ObjectService objectService;

    @PostMapping("/upload")
    public ResponseEntity<ObjectUploadResponse> uploadFile(
            @RequestParam("file") MultipartFile file) {
        log.info("Upload request: {} ({} bytes)", file.getOriginalFilename(), file.getSize());
        return ResponseEntity.ok(objectService.uploadFile(file));
    }

    @GetMapping("/download/{objectId}")
    public ResponseEntity<InputStreamResource> downloadFile(@PathVariable("objectId") String objectId) {
        log.info("Download request for objectId: {}", objectId);

        InputStream inputStream = objectService.downloadFile(objectId);

        var obj = objectService.getObjectMetadata(objectId);
        String objectKey = obj.getMinioObjectKey();
        String filename = objectKey.substring(objectKey.lastIndexOf('/') + 1);

        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8)
                .replace("+", "%20");

        InputStreamResource resource = new InputStreamResource(inputStream);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFilename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

}
