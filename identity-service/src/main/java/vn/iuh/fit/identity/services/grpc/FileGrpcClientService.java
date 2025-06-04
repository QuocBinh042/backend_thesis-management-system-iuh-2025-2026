package vn.iuh.fit.identity.services.grpc;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.iuh.fit.file.proto.FileServiceGrpc;
import vn.iuh.fit.file.proto.TextRequest;
import vn.iuh.fit.file.proto.TextResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileGrpcClient.java
 * @date 5/29/2025 5:12 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class FileGrpcClientService {
    private final FileServiceGrpc.FileServiceBlockingStub fileServiceStub;

    public String sendTextToFileService(String input) {
        TextRequest request = TextRequest.newBuilder()
                .setMessage(input)
                .build();

        TextResponse response = fileServiceStub.sendText(request);
        return response.getReply();
    }


}
