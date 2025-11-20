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
import vn.iuh.grpc.SendWelcomeEmailRequest;
import vn.iuh.grpc.SendWelcomeEmailResponse;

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

    @Override
    public void sendWelcomeEmail(SendWelcomeEmailRequest request,
            StreamObserver<SendWelcomeEmailResponse> responseObserver) {
        try {
            String email = request.getEmail();
            String recipientName = request.getRecipientName();
            String username = request.getUsername();
            String facultyName = request.getFacultyName();
            String facultyCode = request.getFacultyCode();
            String cohortName = request.getCohortName();
            String majorName = request.getMajorName();
            String majorCode = request.getMajorCode();
            String className = request.getClassName();
            String classCode = request.getClassCode();

            Map<String, Object> variables = new HashMap<>();
            variables.put("recipientName", recipientName != null && !recipientName.isEmpty() ? recipientName : null);
            variables.put("username", username != null && !username.isEmpty() ? username : null);
            variables.put("facultyName", facultyName != null && !facultyName.isEmpty() ? facultyName : null);
            variables.put("facultyCode", facultyCode != null && !facultyCode.isEmpty() ? facultyCode : null);
            variables.put("cohortName", cohortName != null && !cohortName.isEmpty() ? cohortName : null);
            variables.put("majorName", majorName != null && !majorName.isEmpty() ? majorName : null);
            variables.put("majorCode", majorCode != null && !majorCode.isEmpty() ? majorCode : null);
            variables.put("className", className != null && !className.isEmpty() ? className : null);
            variables.put("classCode", classCode != null && !classCode.isEmpty() ? classCode : null);

            EmailSendRequest emailRequest = new EmailSendRequest(
                    List.of(new EmailRecipient(email, recipientName)),
                    "Chào mừng đến với hệ thống IPE IUH",
                    MailAlias.NOREPLY,
                    MailTemplateCode.WELCOME_EMAIL,
                    variables,
                    Locale.forLanguageTag("vi"),
                    null);

            String trackingId = mailNotificationService.sendEmail(emailRequest);
            log.info("Welcome email sent successfully. Tracking ID: {}, Email: {}", trackingId, email);

            SendWelcomeEmailResponse response = SendWelcomeEmailResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Welcome email sent successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Failed to send welcome email", e);
            SendWelcomeEmailResponse errorResponse = SendWelcomeEmailResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Failed to send welcome email: " + e.getMessage())
                    .build();
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }
}
