package vn.iuh.fit.document_service.services;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileStorageService {

    String uploadFile(MultipartFile file);

    List<String> uploadFiles(List<MultipartFile> files);

    String uploadFile(byte[] data, String filename, String contentType);
}

