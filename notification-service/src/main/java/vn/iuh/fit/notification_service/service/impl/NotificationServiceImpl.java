package vn.iuh.fit.notification_service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iuh.fit.notification_service.dto.NotificationCreateRequest;
import vn.iuh.fit.notification_service.dto.NotificationPageResponse;
import vn.iuh.fit.notification_service.dto.NotificationResponse;
import vn.iuh.fit.notification_service.entity.Notification;
import vn.iuh.fit.notification_service.enums.AudienceScope;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.mappers.NotificationMapper;
import vn.iuh.fit.notification_service.repository.NotificationRepository;
import vn.iuh.fit.notification_service.service.MailNotificationService;
import vn.iuh.fit.notification_service.service.NotificationService;
import vn.iuh.fit.notification_service.service.RecipientResolver;
import vn.iuh.fit.notification_service.service.document.DocumentAttachmentGrpcClient;
import vn.iuh.fit.notification_service.service.grpc.StudentGrpcClient;
import vn.iuh.grpc.StoredAttachment;
import vn.iuh.fit.notification_service.dto.NotificationDispatchRequest;
import vn.iuh.fit.notification_service.dto.AttachmentResource;
import vn.iuh.fit.notification_service.dto.EmailRecipient;
import vn.iuh.fit.notification_service.dto.EmailSendRequest;
import vn.iuh.fit.notification_service.model.MailAlias;
import vn.iuh.fit.notification_service.model.MailTemplateCode;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final RecipientResolver recipientResolver;
    private final StudentGrpcClient studentGrpcClient;
    private final MailNotificationService mailNotificationService;
    private final DocumentAttachmentGrpcClient documentAttachmentClient;

    @Override
    @Transactional
    public NotificationResponse create(NotificationCreateRequest request) {
        log.info("Creating notification: type={}, audienceType={}, audienceId={}",
                request.getType(), request.getAudienceType(), request.getAudienceId());

        Notification notification = notificationMapper.toEntity(request);
        List<StoredAttachment> storedAttachments = documentAttachmentClient.uploadAttachments(request.getAttachments());
        Map<String, Object> payloadWithAttachments = buildPayloadWithAttachments(
                notification.getPayload(), storedAttachments);
        notification.setPayload(payloadWithAttachments);

        Notification saved = notificationRepository.save(notification);

        log.info("Notification created: id={}", saved.getId());
        return notificationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public List<NotificationResponse> createBatch(List<NotificationCreateRequest> requests) {
        log.info("Creating batch notifications: count={}", requests.size());

        List<Notification> notifications = requests.stream()
                .map(notificationMapper::toEntity)
                .collect(Collectors.toList());

        List<Notification> saved = notificationRepository.saveAll(notifications);

        log.info("Batch notifications created: count={}", saved.size());
        return saved.stream()
                .map(notificationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationPageResponse findByAudience(
            AudienceType audienceType, String audienceId, Pageable pageable) {
        if (audienceId == null || audienceId.isBlank()) {
            return emptyPage(pageable);
        }
        Page<Notification> page;
        try {
            page = notificationRepository
                    .findByAudienceWithGlobal(audienceType, audienceId, pageable);
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid audienceId format when loading notifications: {}", audienceId);
            return emptyPage(pageable);
        }

        return NotificationPageResponse.builder()
                .content(page.getContent().stream()
                        .map(notificationMapper::toResponse)
                        .collect(Collectors.toList()))
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .size(page.getSize())
                .number(page.getNumber())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationPageResponse findByAudienceType(
            AudienceType audienceType, Pageable pageable) {

        Page<Notification> page = notificationRepository
                .findByAudienceTypeOrderByCreatedAtDesc(audienceType, pageable);

        return NotificationPageResponse.builder()
                .content(page.getContent().stream()
                        .map(notificationMapper::toResponse)
                        .collect(Collectors.toList()))
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .size(page.getSize())
                .number(page.getNumber())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(UUID notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));

        notification.markAsRead();
        Notification saved = notificationRepository.save(notification);

        return notificationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void markAllAsRead(AudienceType audienceType, String audienceId) {
        if (audienceId == null || audienceId.isBlank()) {
            return;
        }

        Page<Notification> unreadNotifications;
        try {
            unreadNotifications = notificationRepository
                    .findByAudienceWithGlobal(audienceType, audienceId,
                            org.springframework.data.domain.PageRequest.of(0, 1000));
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid audienceId format when marking all as read: {}", audienceId);
            return;
        }

        unreadNotifications.getContent().forEach(Notification::markAsRead);
        notificationRepository.saveAll(unreadNotifications.getContent());

        log.info("Marked all as read: audienceType={}, audienceId={}, count={}",
                audienceType, audienceId, unreadNotifications.getContent().size());
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(AudienceType audienceType, String audienceId) {
        if (audienceId == null || audienceId.isBlank()) {
            return 0L;
        }

        try {
            return notificationRepository
                    .countByAudienceTypeAndAudienceIdAndReadAtIsNull(audienceType, audienceId);
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid audienceId format when counting unread notifications: {}", audienceId);
            return 0L;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponse findById(UUID id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));

        return notificationMapper.toResponse(notification);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!notificationRepository.existsById(id)) {
            throw new RuntimeException("Notification not found: " + id);
        }
        notificationRepository.deleteById(id);
        log.info("Notification deleted: id={}", id);
    }

    @Override
    public long dispatch(NotificationDispatchRequest request) {
        AudienceScope scope = request.resolveAudienceScope();

        List<StoredAttachment> storedAttachments = documentAttachmentClient.uploadAttachments(request.getAttachments());
        Map<String, Object> payload = buildPayloadWithAttachments(request.getPayload(), storedAttachments);

        if (payload == null) {
            payload = new java.util.HashMap<>();
        }

        // Lưu cohortId vào payload nếu có (cho student notifications)
        if (scope == AudienceScope.COHORT && request.getScopeIds() != null && !request.getScopeIds().isEmpty()) {
            payload.put("cohortId", request.getScopeIds().get(0));
        }

        if (request.getPayload() != null && request.getPayload().containsKey("cohortId")) {
            payload.put("cohortId", request.getPayload().get("cohortId"));
        }

        // Lưu targetAudienceType vào payload để có thể filter khi query danh sách
        if (request.getTargetAudienceType() != null && !request.getTargetAudienceType().isBlank()) {
            payload.put("targetAudienceType", request.getTargetAudienceType().toUpperCase());
        }

        final Map<String, Object> finalPayload = payload;
        
        // Xác định audienceType dựa trên targetAudienceType
        // LOG để debug - CHI TIẾT HƠN
        String rawTargetAudienceType = request.getTargetAudienceType();
        log.info("=== DISPATCH NOTIFICATION DEBUG ===");
        log.info("Raw targetAudienceType from request: '{}' (null: {}, blank: {})", 
                rawTargetAudienceType, 
                rawTargetAudienceType == null, 
                rawTargetAudienceType != null && rawTargetAudienceType.isBlank());
        log.info("audienceScope: '{}', scopeIds: {}", 
                request.getAudienceScope(), request.getScopeIds());
        
        AudienceType finalAudienceType;
        if (rawTargetAudienceType != null && !rawTargetAudienceType.isBlank()) {
            try {
                String normalized = rawTargetAudienceType.trim().toUpperCase();
                log.info("Normalized targetAudienceType: '{}'", normalized);
                finalAudienceType = AudienceType.valueOf(normalized);
                log.info("Successfully parsed targetAudienceType to: {}", finalAudienceType);
            } catch (IllegalArgumentException e) {
                log.error("ERROR: Invalid targetAudienceType: '{}'. Available values: {}", 
                        rawTargetAudienceType, 
                        java.util.Arrays.toString(AudienceType.values()), e);
                log.warn("Defaulting to USER due to parsing error");
                finalAudienceType = AudienceType.USER;
            }
        } else {
            // Mặc định là USER (cho học viên) nếu không có targetAudienceType
            log.warn("WARNING: targetAudienceType is null or blank, defaulting to USER for student notifications");
            finalAudienceType = AudienceType.USER;
        }
        
        log.info("Final audienceType decision: {}", finalAudienceType);
        log.info("=== END DEBUG ===");
        
        List<NotificationCreateRequest> toCreate;
        List<String> recipientIdsForEmail = new ArrayList<>(); // Dùng để gửi email sau
        
        // Xử lý gửi cho khoa (FACULTY hoặc ALL_FACULTIES)
        // - FACULTY: gửi cho khoa cụ thể (scopeIds chứa facultyIds)
        // - ALL_FACULTIES: gửi cho tất cả khoa
        if (finalAudienceType == AudienceType.FACULTY || finalAudienceType == AudienceType.ALL_FACULTIES) {
            // KHÔNG cần gọi recipientResolver vì không cần lấy danh sách user IDs
            // Chỉ lưu notification với audienceType = FACULTY và audienceId = facultyId
            // Các user thuộc khoa đó sẽ tự động thấy notification khi filter
            
            if (finalAudienceType == AudienceType.ALL_FACULTIES) {
                // Gửi cho tất cả khoa - tạo 1 notification với audienceType = ALL_FACULTIES, audienceId = null
                toCreate = List.of(NotificationCreateRequest.builder()
                        .audienceType(AudienceType.ALL_FACULTIES)
                        .audienceId(null)
                        .type(request.getType())
                        .category(request.getCategory())
                        .documentType(request.getDocumentType())
                        .title(request.getTitle())
                        .content(request.getContent())
                        .payload(new java.util.HashMap<>(finalPayload))
                                .actionUrl(request.getActionUrl())
                                .createdBy(request.getCreatedBy())
                                .isSystem(request.isSystem())
                                .build());
            } else {
                // Gửi cho khoa cụ thể - tạo notification cho mỗi facultyId
                List<String> facultyIds = request.getScopeIds() != null ? request.getScopeIds() : List.of();
                if (facultyIds.isEmpty()) {
                    log.error("ERROR: No faculty IDs provided for FACULTY audience type. scopeIds: {}", request.getScopeIds());
                    return 0L;
                }
                
                log.info("Creating FACULTY notifications for {} faculties: {}", facultyIds.size(), facultyIds);
                toCreate = facultyIds.stream()
                        .map(facultyId -> {
                            NotificationCreateRequest req = NotificationCreateRequest.builder()
                                    .audienceType(AudienceType.FACULTY)  // QUAN TRỌNG: Set audienceType = FACULTY
                                    .audienceId(facultyId)
                                    .type(request.getType())
                                    .category(request.getCategory())
                                    .documentType(request.getDocumentType())
                                    .title(request.getTitle())
                                    .content(request.getContent())
                                    .payload(new java.util.HashMap<>(finalPayload))
                                    .actionUrl(request.getActionUrl())
                                    .createdBy(request.getCreatedBy())
                                    .isSystem(request.isSystem())
                                    .build();
                            log.info("Created FACULTY notification request: audienceType={}, audienceId={}, title={}", 
                                    req.getAudienceType(), req.getAudienceId(), req.getTitle());
                            return req;
                        })
                        .collect(Collectors.toList());
            }
        } else {
            // Gửi cho học viên (USER hoặc ALL_STUDENTS)
            // CẦN gọi recipientResolver để lấy danh sách student IDs
            // RecipientResolver sẽ filter theo:
            // - Cohort (nếu audienceScope = COHORT)
            // - Tất cả học viên (nếu audienceScope = ALL_STUDENTS)
            // - Danh sách học viên cụ thể (nếu audienceScope = USER_LIST)
            // KHÔNG filter theo degreeLevel và masterTrack nữa (đã bỏ)
            recipientIdsForEmail = recipientResolver.resolve(scope, request.getScopeIds(), null, null);
            if (recipientIdsForEmail.isEmpty()) {
                log.warn("No recipients resolved for audienceScope={}, scopeIds={}",
                        scope, request.getScopeIds());
                return 0L;
            }
            
            log.info("Resolved {} student recipients for scope={}, cohortIds={}, targetAudienceType={}",
                    recipientIdsForEmail.size(), scope, request.getScopeIds(), finalAudienceType);
            
            // Nếu targetAudienceType là ALL_STUDENTS, tạo thêm một notification summary
            // với audienceType = ALL_STUDENTS để có thể filter trong danh sách
            if (finalAudienceType == AudienceType.ALL_STUDENTS) {
                List<NotificationCreateRequest> summaryAndUserNotifications = new ArrayList<>();
                
                // Notification summary với audienceType = ALL_STUDENTS
                summaryAndUserNotifications.add(NotificationCreateRequest.builder()
                        .audienceType(AudienceType.ALL_STUDENTS)
                        .audienceId(null) // null vì gửi cho tất cả students
                        .type(request.getType())
                        .category(request.getCategory())
                        .documentType(request.getDocumentType())
                        .title(request.getTitle())
                        .content(request.getContent())
                        .payload(new java.util.HashMap<>(finalPayload))
                                .actionUrl(request.getActionUrl())
                                .createdBy(request.getCreatedBy())
                                .isSystem(request.isSystem())
                                .build());
                
                // Các notifications riêng cho từng student với audienceType = USER
                List<NotificationCreateRequest> userNotifications = recipientIdsForEmail.stream()
                        .map(id -> NotificationCreateRequest.builder()
                                .audienceType(AudienceType.USER)
                                .audienceId(id)
                                .type(request.getType())
                                .category(request.getCategory())
                                .documentType(request.getDocumentType())
                                .title(request.getTitle())
                                .content(request.getContent())
                                .payload(new java.util.HashMap<>(finalPayload))
                                .actionUrl(request.getActionUrl())
                                .createdBy(request.getCreatedBy())
                                .isSystem(request.isSystem())
                                .build())
                        .collect(Collectors.toList());
                
                summaryAndUserNotifications.addAll(userNotifications);
                toCreate = summaryAndUserNotifications;
            } else {
                // Với các trường hợp khác (USER thông thường), chỉ tạo notifications riêng
                // Lưu với audienceType = USER và audienceId = studentId
                // Payload đã chứa cohortId, degreeLevel và targetAudienceType để có thể filter sau
                toCreate = recipientIdsForEmail.stream()
                        .map(id -> NotificationCreateRequest.builder()
                                .audienceType(AudienceType.USER)
                                .audienceId(id)
                                .type(request.getType())
                                .category(request.getCategory())
                                .documentType(request.getDocumentType())
                                .title(request.getTitle())
                                .content(request.getContent())
                                .payload(new java.util.HashMap<>(finalPayload))
                                .actionUrl(request.getActionUrl())
                                .createdBy(request.getCreatedBy())
                                .isSystem(request.isSystem())
                                .build())
                        .collect(Collectors.toList());
            }
        }

        log.info("About to create {} notifications with audienceTypes: {}", 
                toCreate.size(), 
                toCreate.stream().map(NotificationCreateRequest::getAudienceType).collect(Collectors.toList()));
        
        List<NotificationResponse> created = createBatch(toCreate);
        
        log.info("Successfully dispatched {} notifications. Final audienceType decision was: {}", 
                created.size(), finalAudienceType);
        
        // Verify created notifications have correct audienceType
        if (!created.isEmpty()) {
            log.info("First notification created: id={}, audienceType={}, audienceId={}", 
                    created.get(0).getId(), 
                    created.get(0).getAudienceType(), 
                    created.get(0).getAudienceId());
        }

        // Chỉ gửi email cho học viên (khi có recipientIdsForEmail)
        // Đối với khoa, có thể implement logic gửi email riêng sau nếu cần
        if (request.isSendEmail() && !recipientIdsForEmail.isEmpty()) {
            System.out.println("Sending email to " + recipientIdsForEmail.size() + " recipients.");
            sendEmailForRecipients(request, recipientIdsForEmail);
        } else if (request.isSendEmail() && (finalAudienceType == AudienceType.FACULTY || finalAudienceType == AudienceType.ALL_FACULTIES)) {
            log.warn("Email sending for FACULTY audience type is not yet implemented. Notification saved but email not sent.");
        }

        return created.size();
    }

    private void sendEmailForRecipients(NotificationDispatchRequest request, List<String> recipientIds) {
        List<EmailRecipient> emailRecipients = new ArrayList<>();
        for (String userId : recipientIds) {
            System.out.println("Resolving email for userId: " + userId);
            String email = studentGrpcClient.getEmail(userId);
            if (email == null && userId.contains("@")) {
                email = userId;
            }
            if (email != null && !email.isBlank()) {
                emailRecipients.add(new EmailRecipient(email, null));
            } else {
                log.warn("Skip email for userId {} because no email was resolved", userId);
            }
        }

        if (emailRecipients.isEmpty()) {
            log.warn("Skip email dispatch because no email addresses resolved");
            return;
        }

        Map<String, Object> variables = new java.util.HashMap<>();
        if (request.getPayload() != null) {
            variables.putAll(request.getPayload());
        }
        if (request.getEmailVariables() != null) {
            variables.putAll(request.getEmailVariables());
        }
        variables.putIfAbsent("title", request.getTitle());
        variables.putIfAbsent("content", request.getContent());
        variables.putIfAbsent("message", request.getContent());
        variables.putIfAbsent("ctaUrl", request.getActionUrl());
        variables.putIfAbsent("ctaText", "Xem chi tiết");

        EmailSendRequest emailSendRequest = new EmailSendRequest(
                emailRecipients,
                request.getEmailSubject() != null ? request.getEmailSubject() : request.getTitle(),
                MailAlias.NOREPLY,
                request.getEmailTemplate() != null ? request.getEmailTemplate() : MailTemplateCode.GENERIC_NOTIFICATION,
                variables,
                Locale.forLanguageTag("vi"),
                null,
                convertAttachments(request.getAttachments()));

        String trackingId = mailNotificationService.sendEmail(emailSendRequest);
        log.info("Email broadcast dispatched, trackingId={}, recipientCount={}", trackingId, emailRecipients.size());
    }

    private List<AttachmentResource> convertAttachments(List<AttachmentResource> attachments) {
        if (attachments == null) {
            return List.of();
        }
        return attachments;
    }

    private Map<String, Object> buildPayloadWithAttachments(
            Map<String, Object> currentPayload,
            List<StoredAttachment> storedAttachments) {
        boolean hasPayload = currentPayload != null && !currentPayload.isEmpty();
        boolean hasAttachments = storedAttachments != null && !storedAttachments.isEmpty();

        if (!hasPayload && !hasAttachments) {
            return null;
        }

        Map<String, Object> merged = new java.util.HashMap<>();
        if (hasPayload) {
            merged.putAll(currentPayload);
        }

        if (hasAttachments) {
            List<Map<String, Object>> attachmentPayload = storedAttachments.stream()
                    .map(att -> {
                        Map<String, Object> map = new java.util.HashMap<>();
                        map.put("id", att.getId());
                        map.put("filename", att.getFilename());
                        map.put("mimeType", att.getMimeType());
                        map.put("fileSize", att.getFileSize());
                        map.put("fileUrl", att.getFileUrl());
                        return map;
                    })
                    .collect(Collectors.toList());
            merged.put("attachments", attachmentPayload);
        }

        return merged;
    }

    private NotificationPageResponse emptyPage(Pageable pageable) {
        return NotificationPageResponse.builder()
                .content(Collections.emptyList())
                .totalPages(0)
                .totalElements(0)
                .size(pageable.getPageSize())
                .number(pageable.getPageNumber())
                .first(true)
                .last(true)
                .build();
    }
}
