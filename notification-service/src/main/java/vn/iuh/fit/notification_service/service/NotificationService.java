package vn.iuh.fit.notification_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iuh.fit.notification_service.dto.NotificationCreateRequest;
import vn.iuh.fit.notification_service.dto.NotificationDispatchRequest;
import vn.iuh.fit.notification_service.dto.NotificationPageResponse;
import vn.iuh.fit.notification_service.dto.NotificationResponse;
import vn.iuh.fit.notification_service.enums.AudienceType;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    
    NotificationResponse create(NotificationCreateRequest request);
    
    List<NotificationResponse> createBatch(List<NotificationCreateRequest> requests);
    
    NotificationPageResponse findByAudience(
            AudienceType audienceType, String audienceId, Pageable pageable);
    
    NotificationPageResponse findByAudienceType(
            AudienceType audienceType, Pageable pageable);
    
    NotificationResponse markAsRead(UUID notificationId);
    
    void markAllAsRead(AudienceType audienceType, String audienceId);
    
    long countUnread(AudienceType audienceType, String audienceId);
    
    NotificationResponse findById(UUID id);
    
    void delete(UUID id);

    /**
     * Fan-out notification to audience scope (via gRPC) and optionally send email with inline attachments.
     */
    long dispatch(NotificationDispatchRequest request);
}
