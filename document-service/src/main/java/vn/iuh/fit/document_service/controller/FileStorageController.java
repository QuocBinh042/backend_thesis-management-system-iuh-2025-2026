package vn.iuh.fit.document_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.iuh.fit.document_service.services.FileStorageService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/files/storage")
@RequiredArgsConstructor
@Slf4j
public class FileStorageController {

    private final FileStorageService fileStorageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestPart(name = "file", required = false) MultipartFile file,
            @RequestPart(name = "files", required = false) List<MultipartFile> files) {
        
        if (file != null && !file.isEmpty()) {
            String fileUrl = fileStorageService.uploadFile(file);
            Map<String, Object> response = new HashMap<>();
            response.put("fileUrl", fileUrl);
            response.put("filename", file.getOriginalFilename());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
        
        if (files != null && !files.isEmpty()) {
            List<String> fileUrls = fileStorageService.uploadFiles(files);
            Map<String, Object> response = new HashMap<>();
            response.put("fileUrls", fileUrls);
            response.put("count", fileUrls.size());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
        
        return ResponseEntity.badRequest().build();
    }
}

