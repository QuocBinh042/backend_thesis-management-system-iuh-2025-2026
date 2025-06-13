package vn.iuh.fit.file.services.grpc;

import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;
import vn.iuh.fit.file.proto.FileServiceGrpc;
import vn.iuh.fit.file.proto.TextRequest;
import vn.iuh.fit.file.proto.TextResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileServiceGrpcImpl.java
 * @date 5/29/2025 4:34 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@GrpcService
public class FileServiceGrpcImpl extends FileServiceGrpc.FileServiceImplBase {


    @Override
    public void sendText(TextRequest request, StreamObserver<TextResponse> responseObserver) {
        String input = request.getMessage();
        String reply = "FileService received:: " + input;
        long now = System.currentTimeMillis();

        TextResponse response = TextResponse.newBuilder()
                .setReply(reply)
                .setTimestamp(now)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
