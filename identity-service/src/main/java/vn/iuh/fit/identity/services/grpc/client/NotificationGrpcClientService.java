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
import vn.iuh.grpc.SendWelcomeEmailRequest;
import vn.iuh.grpc.SendWelcomeEmailResponse;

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

    public Mono<SendWelcomeEmailResponse> sendWelcomeEmail(String email, String recipientName, String username,
            String facultyName, String facultyCode, String cohortName, String majorName, String majorCode,
            String className, String classCode) {
        return Mono.create(sink -> {
            SendWelcomeEmailRequest request = SendWelcomeEmailRequest.newBuilder()
                    .setEmail(email)
                    .setRecipientName(recipientName != null ? recipientName : "")
                    .setUsername(username != null ? username : "")
                    .setFacultyName(facultyName != null ? facultyName : "")
                    .setFacultyCode(facultyCode != null ? facultyCode : "")
                    .setCohortName(cohortName != null ? cohortName : "")
                    .setMajorName(majorName != null ? majorName : "")
                    .setMajorCode(majorCode != null ? majorCode : "")
                    .setClassName(className != null ? className : "")
                    .setClassCode(classCode != null ? classCode : "")
                    .build();

            notificationServiceStub.sendWelcomeEmail(request, new StreamObserver<SendWelcomeEmailResponse>() {
                @Override
                public void onNext(SendWelcomeEmailResponse response) {
                    sink.success(response);
                }

                @Override
                public void onError(Throwable t) {
                    log.error("Error sending welcome email: {}", t.getMessage());
                    sink.error(t);
                }

                @Override
                public void onCompleted() {
                }
            });
        });
    }
}

