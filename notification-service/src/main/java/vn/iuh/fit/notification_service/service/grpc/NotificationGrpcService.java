package vn.iuh.fit.notification_service.service.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.iuh.fit.notification_service.config.NotificationMailProperties;
import vn.iuh.fit.notification_service.dto.EmailRecipient;
import vn.iuh.fit.notification_service.dto.EmailSendRequest;
import vn.iuh.fit.notification_service.dto.NotificationDispatchRequest;
import vn.iuh.fit.notification_service.model.MailAlias;
import vn.iuh.fit.notification_service.model.MailTemplateCode;
import vn.iuh.fit.notification_service.service.MailNotificationService;
import vn.iuh.fit.notification_service.service.NotificationService;
import vn.iuh.grpc.NotificationServiceGrpc;
import vn.iuh.grpc.SendForgotPasswordOtpRequest;
import vn.iuh.grpc.SendForgotPasswordOtpResponse;
import vn.iuh.grpc.SendWelcomeEmailRequest;
import vn.iuh.grpc.SendWelcomeEmailResponse;
import vn.iuh.grpc.SendNotificationRequest;
import vn.iuh.grpc.SendNotificationResponse;
import vn.iuh.fit.notification_service.enums.AudienceScope;
import vn.iuh.fit.notification_service.enums.NotificationCategory;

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
    private final NotificationService notificationService;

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
                    null,
                    List.of());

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
                    null,
                    List.of());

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

    @Override
    public void sendNotification(SendNotificationRequest request,
            StreamObserver<SendNotificationResponse> responseObserver) {
        try {
            NotificationDispatchRequest dispatchRequest = NotificationDispatchRequest.builder()
                    .audienceScope(AudienceScope.parse(request.getAudienceScope()))
                    .scopeIds(request.getScopeIdsList())
                    .type(request.getType())
                    .category(NotificationCategory.valueOf(request.getCategory()))
                    .documentType(request.getDocumentType())
                    .title(request.getTitle())
                    .content(request.getContent())
                    .payload(new HashMap<>(request.getPayloadMap()))
                    .actionUrl(request.getActionUrl())
                    .createdBy(request.getCreatedBy())
                    .isSystem(false)
                    .sendEmail(request.getSendEmail())
                    .emailSubject(request.getEmailSubject())
                    .emailVariables(new HashMap<>(request.getEmailVariablesMap()))
                    .attachments(convertAttachments(request))
                    .build();

            long created = notificationService.dispatch(dispatchRequest);
            SendNotificationResponse response = SendNotificationResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Notification dispatched")
                    .setCreatedCount(created)
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception ex) {
            log.error("Failed to send notification via gRPC", ex);
            SendNotificationResponse response = SendNotificationResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage(ex.getMessage())
                    .setCreatedCount(0)
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }

    private List<vn.iuh.fit.notification_service.dto.AttachmentResource> convertAttachments(SendNotificationRequest request) {
        if (request.getAttachmentsList().isEmpty()) {
            return List.of();
        }
        List<vn.iuh.fit.notification_service.dto.AttachmentResource> resources = new java.util.ArrayList<>();
        for (var att : request.getAttachmentsList()) {
            String base64 = java.util.Base64.getEncoder().encodeToString(att.getData().toByteArray());
            resources.add(new vn.iuh.fit.notification_service.dto.AttachmentResource(
                    att.getFilename(),
                    att.getMimeType(),
                    base64
            ));
        }
        return resources;
    }
}
