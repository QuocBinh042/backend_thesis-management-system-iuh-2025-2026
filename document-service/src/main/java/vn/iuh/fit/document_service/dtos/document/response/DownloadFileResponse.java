package vn.iuh.fit.document_service.dtos.document.response;

import java.io.InputStream;

public record DownloadFileResponse(
        InputStream inputStream,
        String fileName,
        String mimeType,
        long sizeBytes) {
}
