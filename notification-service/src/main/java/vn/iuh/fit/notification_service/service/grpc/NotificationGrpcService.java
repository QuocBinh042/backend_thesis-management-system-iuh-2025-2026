package vn.iuh.fit.notification_service.service.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.iuh.fit.notification_service.config.NotificationMailProperties;
import vn.iuh.fit.notification_service.dto.EmailRecipient;
import vn.iuh.fit.notification_service.dto.EmailSendRequest;
import vn.iuh.fit.notification_service.model.MailAlias;
import vn.iuh.fit.notification_service.model.MailTemplateCode;
import vn.iuh.fit.notification_service.service.MailNotificationService;
import vn.iuh.grpc.NotificationServiceGrpc;
import vn.iuh.grpc.SendForgotPasswordOtpRequest;
import vn.iuh.grpc.SendForgotPasswordOtpResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class NotificationGrpcService extends NotificationServiceGrpc.NotificationServiceImplBase {

    private final MailNotificationService mailNotificationService;
    private final NotificationMailProperties mailProperties;

    @Override
    public void sendForgotPasswordOtp(SendForgotPasswordOtpRequest request,
            StreamObserver<SendForgotPasswordOtpResponse> responseObserver) {
        try {
            String email = request.getEmail();
            String otp = request.getOtp();
            String recipientName = request.getRecipientName();
            String username = request.getUsername();

            Map<String, Object> variables = new HashMap<>();
            variables.put("otp", otp);
            variables.put("recipientName", recipientName != null && !recipientName.isEmpty() ? recipientName : null);
            variables.put("username", username != null && !username.isEmpty() ? username : null);

            EmailSendRequest emailRequest = new EmailSendRequest(
                    List.of(new EmailRecipient(email, recipientName)),
                    "Mã xác thực khôi phục mật khẩu - IPE IUH",
                    MailAlias.NOREPLY,
                    MailTemplateCode.FORGOT_PASSWORD_OTP,
                    variables,
                    Locale.forLanguageTag("vi"),
                    null);

            String trackingId = mailNotificationService.sendEmail(emailRequest);
            log.info("Forgot password OTP email sent successfully. Tracking ID: {}, Email: {}", trackingId, email);

            SendForgotPasswordOtpResponse response = SendForgotPasswordOtpResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("OTP email sent successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Failed to send forgot password OTP email", e);
            SendForgotPasswordOtpResponse errorResponse = SendForgotPasswordOtpResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Failed to send OTP email: " + e.getMessage())
                    .build();
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }
}
