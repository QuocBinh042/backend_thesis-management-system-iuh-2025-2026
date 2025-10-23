package vn.iuh.fit.document_service.services;

import java.io.InputStream;

import org.springframework.web.multipart.MultipartFile;

import vn.iuh.fit.document_service.dtos.object.response.ObjectUploadResponse;

public interface ObjectService {
    ObjectUploadResponse uploadFile(MultipartFile file);

    InputStream downloadFile(String objectId);

    vn.iuh.fit.document_service.entity.Object getObjectMetadata(String objectId);
}
