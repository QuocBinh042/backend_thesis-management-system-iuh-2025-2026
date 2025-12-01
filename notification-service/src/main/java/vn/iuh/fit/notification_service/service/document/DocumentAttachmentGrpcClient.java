package vn.iuh.fit.notification_service.service.document;

import com.google.protobuf.ByteString;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import vn.iuh.fit.notification_service.dto.AttachmentResource;
import vn.iuh.grpc.AttachmentResourceRequest;
import vn.iuh.grpc.AttachmentServiceGrpc;
import vn.iuh.grpc.StoredAttachment;
import vn.iuh.grpc.UploadAttachmentsRequest;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DocumentAttachmentGrpcClient {

    @GrpcClient("document-service")
    private AttachmentServiceGrpc.AttachmentServiceBlockingStub attachmentServiceBlockingStub;

    public List<StoredAttachment> uploadAttachments(List<AttachmentResource> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return List.of();
        }

        UploadAttachmentsRequest.Builder requestBuilder = UploadAttachmentsRequest.newBuilder();
        for (AttachmentResource attachment : attachments) {
            byte[] data = attachment.getData();
            if (data == null || data.length == 0) {
                continue;
            }
            requestBuilder.addAttachments(AttachmentResourceRequest.newBuilder()
                    .setFilename(attachment.getFilename())
                    .setMimeType(attachment.getMimeType())
                    .setData(ByteString.copyFrom(data))
                    .build());
        }

        if (requestBuilder.getAttachmentsCount() == 0) {
            return List.of();
        }

        return attachmentServiceBlockingStub.uploadAttachments(requestBuilder.build()).getAttachmentsList();
    }
}
