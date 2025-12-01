package vn.iuh.fit.document_service.services;

import org.springframework.core.io.InputStreamResource;
import vn.iuh.fit.document_service.dtos.attachment.AttachmentUploadRequest;
import vn.iuh.fit.document_service.dtos.attachment.AttachmentUploadResponse;

import java.util.List;
import java.util.UUID;

public interface AttachmentFileService {

    List<AttachmentUploadResponse> uploadAttachments(List<AttachmentUploadRequest> requests);

    AttachmentUploadResponse findById(UUID id);

    AttachmentDownloadResult download(UUID id);

    record AttachmentDownloadResult(AttachmentUploadResponse metadata, InputStreamResource resource) {
    }
}
