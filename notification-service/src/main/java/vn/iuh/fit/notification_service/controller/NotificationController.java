package vn.iuh.fit.notification_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vn.iuh.fit.notification_service.dto.*;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.service.MailNotificationService;
import vn.iuh.fit.notification_service.service.NotificationService;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final MailNotificationService mailNotificationService;
    private final NotificationService notificationService;
    
    @PostMapping("/emails")
    public ResponseEntity<EmailDispatchResponse> sendEmail(@Valid @RequestBody EmailSendRequest request) {
        String trackingId = mailNotificationService.sendEmail(request);
        EmailDispatchResponse response = new EmailDispatchResponse(trackingId, "QUEUED");
        return ResponseEntity.accepted().body(response);
    }
    
    @PostMapping
    public ResponseEntity<NotificationResponse> create(@Valid @RequestBody NotificationCreateRequest request) {
        NotificationResponse response = notificationService.create(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/me")
    public ResponseEntity<NotificationPageResponse> getMyNotifications(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        String userId = jwt.getSubject();
        Pageable pageable = PageRequest.of(page, size);
        
        NotificationPageResponse response = notificationService.findByAudience(
                AudienceType.USER, userId, pageable);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/audience/{audienceType}")
    public ResponseEntity<NotificationPageResponse> getByAudienceType(
            @PathVariable AudienceType audienceType,
            @RequestParam(required = false) String audienceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        NotificationPageResponse response;
        
        if (audienceId != null) {
            response = notificationService.findByAudience(audienceType, audienceId, pageable);
        } else {
            response = notificationService.findByAudienceType(audienceType, pageable);
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getById(@PathVariable UUID id) {
        NotificationResponse response = notificationService.findById(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable UUID id) {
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
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        notificationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

