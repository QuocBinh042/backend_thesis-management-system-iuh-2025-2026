package vn.iuh.fit.document_service.services;

import java.util.UUID;

import org.springframework.core.io.InputStreamResource;
import org.springframework.web.multipart.MultipartFile;

import vn.iuh.fit.document_service.dtos.file.response.FileUploadResponse;

public interface FileUploadService {

    FileUploadResponse uploadSubmissionFile(UUID submissionDocumentId, MultipartFile file);

    InputStreamResource downloadSubmissionFile(UUID submissionDocumentId);

    String getSubmissionFileUrl(UUID submissionDocumentId);
}









