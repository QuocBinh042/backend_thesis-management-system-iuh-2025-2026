package vn.iuh.fit.document_service.services.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.iuh.fit.document_service.dtos.attachment.AttachmentUploadRequest;
import vn.iuh.fit.document_service.dtos.attachment.AttachmentUploadResponse;
import vn.iuh.fit.document_service.services.AttachmentFileService;
import vn.iuh.grpc.AttachmentServiceGrpc;
import vn.iuh.grpc.AttachmentResourceRequest;
import vn.iuh.grpc.StoredAttachment;
import vn.iuh.grpc.UploadAttachmentsRequest;
import vn.iuh.grpc.UploadAttachmentsResponse;

import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class AttachmentGrpcService extends AttachmentServiceGrpc.AttachmentServiceImplBase {

    private final AttachmentFileService attachmentFileService;

    @Override
    public void uploadAttachments(UploadAttachmentsRequest request,
                                  StreamObserver<UploadAttachmentsResponse> responseObserver) {
        try {
            if (request.getAttachmentsCount() == 0) {
                responseObserver.onNext(UploadAttachmentsResponse.newBuilder().build());
                responseObserver.onCompleted();
                return;
            }

            List<AttachmentUploadRequest> uploadRequests = request.getAttachmentsList().stream()
                    .map(this::mapRequest)
                    .collect(Collectors.toList());

            List<AttachmentUploadResponse> stored = attachmentFileService.uploadBase64(uploadRequests);

            UploadAttachmentsResponse response = UploadAttachmentsResponse.newBuilder()
                    .addAllAttachments(stored.stream()
                            .map(this::mapResponse)
                            .collect(Collectors.toList()))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception ex) {
            log.error("Failed to store attachments via gRPC", ex);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Unable to store attachments")
                    .withCause(ex)
                    .asRuntimeException());
        }
    }

    private AttachmentUploadRequest mapRequest(AttachmentResourceRequest attachment) {
        String base64Data = Base64.getEncoder().encodeToString(attachment.getData().toByteArray());
        return AttachmentUploadRequest.builder()
                .filename(attachment.getFilename())
                .mimeType(attachment.getMimeType())
                .base64Data(base64Data)
                .build();
    }

    private StoredAttachment mapResponse(AttachmentUploadResponse response) {
        StoredAttachment.Builder builder = StoredAttachment.newBuilder()
                .setFilename(response.getFilename())
                .setMimeType(response.getMimeType())
                .setFileSize(response.getFileSize())
                .setFileUrl(response.getFileUrl());
        if (response.getId() != null) {
            builder.setId(response.getId().toString());
        }
        return builder.build();
    }
}
