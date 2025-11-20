package vn.iuh.fit.identity.services.grpc.client;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.grpc.NotificationServiceGrpc;
import vn.iuh.grpc.SendForgotPasswordOtpRequest;
import vn.iuh.grpc.SendForgotPasswordOtpResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationGrpcClientService {

    @GrpcClient("notification-service")
    private NotificationServiceGrpc.NotificationServiceStub notificationServiceStub;

    public Mono<SendForgotPasswordOtpResponse> sendForgotPasswordOtp(String email, String otp, String recipientName, String username) {
        return Mono.create(sink -> {
            SendForgotPasswordOtpRequest request = SendForgotPasswordOtpRequest.newBuilder()
                    .setEmail(email)
                    .setOtp(otp)
                    .setRecipientName(recipientName != null ? recipientName : "")
                    .setUsername(username != null ? username : "")
                    .build();

            notificationServiceStub.sendForgotPasswordOtp(request, new StreamObserver<SendForgotPasswordOtpResponse>() {
                @Override
                public void onNext(SendForgotPasswordOtpResponse response) {
                    sink.success(response);
                }

                @Override
                public void onError(Throwable t) {
                    log.error("Error sending forgot password OTP email: {}", t.getMessage());
                    sink.error(t);
                }

                @Override
                public void onCompleted() {
                }
            });
        });
    }
}

