package vn.iuh.fit.identity.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.iuh.fit.file.proto.FileServiceGrpc;
import vn.iuh.fit.file.proto.TextRequest;
import vn.iuh.fit.file.proto.TextResponse;

/**
 * @file FileGrpcClient.java
 * @author IUH Software Development Team
 * @date 5/29/2025 5:12 PM
 * @version 1.0
 * @project Thesis Management System
 * @since 1.0
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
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
