package vn.iuh.fit.notification_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iuh.fit.notification_service.dto.*;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.DocumentType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;
import vn.iuh.fit.notification_service.service.MailNotificationService;
import vn.iuh.fit.notification_service.service.NotificationService;
import vn.iuh.fit.notification_service.service.NotificationSearchService;

import java.util.UUID;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final MailNotificationService mailNotificationService;
    private final NotificationService notificationService;
    private final NotificationSearchService notificationSearchService;

    @PostMapping("/emails")
    public ResponseEntity<EmailDispatchResponse> sendEmail(@Valid @RequestBody EmailSendRequest request) {
        String trackingId = mailNotificationService.sendEmail(request);
        EmailDispatchResponse response = new EmailDispatchResponse(trackingId, "QUEUED");
        return ResponseEntity.accepted().body(response);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<NotificationResponse> create(@Valid @RequestBody NotificationCreateRequest request) {
        NotificationResponse response = notificationService.create(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<NotificationResponse> createMultipart(
            @Valid @RequestPart("payload") NotificationCreateRequest request,
            @RequestPart(name = "attachments", required = false) List<MultipartFile> files) {
        List<AttachmentResource> attachmentResources = convertMultipartFiles(files);
        if (!attachmentResources.isEmpty()) {
            request.setAttachments(attachmentResources);
        }
        NotificationResponse response = notificationService.create(request);
        return ResponseEntity.ok(response);
    }

    // @PostMapping(value = "/broadcast", consumes =
    // MediaType.APPLICATION_JSON_VALUE)
    // public ResponseEntity<Map<String, Object>> broadcast(@Valid @RequestBody
    // NotificationDispatchRequest request) {
    // long created = notificationService.dispatch(request);
    // return ResponseEntity.ok(Map.of("created", created));
    // }

    @PostMapping(value = "/broadcast", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> broadcastMultipart(
            @Valid @RequestPart("payload") NotificationDispatchRequest request,
            @RequestPart(name = "attachments", required = false) List<MultipartFile> files) {
        log.info("Received broadcastMultipart request - targetAudienceType: '{}', audienceScope: '{}', scopeIds: {}",
                request.getTargetAudienceType(), request.getAudienceScope(), request.getScopeIds());
        List<AttachmentResource> attachmentResources = convertMultipartFiles(files);
        if (!attachmentResources.isEmpty()) {
            request.setAttachments(attachmentResources);
        }
        long created = notificationService.dispatch(request);
        return ResponseEntity.ok(Map.of("created", created));
    }

    @PostMapping(value = "/broadcast", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> broadcast(@Valid @RequestBody NotificationDispatchRequest request) {
        log.info("Received broadcast JSON request - targetAudienceType: '{}', audienceScope: '{}', scopeIds: {}",
                request.getTargetAudienceType(), request.getAudienceScope(), request.getScopeIds());
        long created = notificationService.dispatch(request);
        return ResponseEntity.ok(Map.of("created", created));
    }

    @GetMapping("/me")
    public ResponseEntity<NotificationPageResponse> getMyNotifications(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        String userId = jwt.getSubject();

        NotificationPageResponse response = notificationService.findByAudience(
                AudienceType.USER, userId, pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/audience/{audienceType}")
    public ResponseEntity<NotificationPageResponse> getByAudienceType(
            @PathVariable("audienceType") AudienceType audienceType,
            @RequestParam(name = "audienceId", required = false) String audienceId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        NotificationPageResponse response;

        if (audienceId != null) {
            response = notificationService.findByAudience(audienceType, audienceId, pageable);
        } else {
            response = notificationService.findByAudienceType(audienceType, pageable);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<NotificationPageResponse> search(
            @RequestParam(name = "searchText", required = false) String searchText,
            @RequestParam(name = "category", required = false) NotificationCategory category,
            @RequestParam(name = "documentType", required = false) DocumentType documentType,
            @RequestParam(name = "audienceType", required = false) AudienceType audienceType,
            @RequestParam(name = "audienceId", required = false) String audienceId,
            @RequestParam(name = "degreeLevel", required = false) String degreeLevel,
            @RequestParam(name = "cohortId", required = false) String cohortId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        NotificationPageResponse response = notificationSearchService.search(
                searchText, category, documentType, audienceType, audienceId, degreeLevel, cohortId, pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getById(@PathVariable("id") UUID id) {
        NotificationResponse response = notificationService.findById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable("id") UUID id) {
        NotificationResponse response = notificationService.markAsRead(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        notificationService.markAllAsRead(AudienceType.USER, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me/unread-count")
    public ResponseEntity<Long> getUnreadCount(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        long count = notificationService.countUnread(AudienceType.USER, userId);
        return ResponseEntity.ok(count);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        notificationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private List<AttachmentResource> convertMultipartFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return List.of();
        }
        List<AttachmentResource> resources = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            try {
                resources.add(AttachmentResource.builder()
                        .filename(file.getOriginalFilename() != null ? file.getOriginalFilename() : file.getName())
                        .mimeType(file.getContentType() != null ? file.getContentType()
                                : MediaType.APPLICATION_OCTET_STREAM_VALUE)
                        .data(file.getBytes())
                        .build());
            } catch (Exception ex) {
                throw new RuntimeException("Unable to read attachment " + file.getOriginalFilename(), ex);
            }
        }
        return resources;
    }
}
