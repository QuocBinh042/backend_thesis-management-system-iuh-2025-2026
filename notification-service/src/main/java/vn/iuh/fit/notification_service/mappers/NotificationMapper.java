package vn.iuh.fit.notification_service.mappers;

import org.springframework.stereotype.Component;
import vn.iuh.fit.notification_service.dto.NotificationCreateRequest;
import vn.iuh.fit.notification_service.dto.NotificationResponse;
import vn.iuh.fit.notification_service.entity.Notification;
import vn.iuh.fit.notification_service.enums.DocumentType;
import vn.iuh.fit.notification_service.enums.DegreeLevel;
import vn.iuh.fit.notification_service.enums.MasterTrack;

@Component
public class NotificationMapper {

    public Notification toEntity(NotificationCreateRequest request) {
        return Notification.builder()
                .audienceType(request.getAudienceType())
                .audienceId(request.getAudienceId())
                .type(request.getType())
                .category(request.getCategory())
                .documentType(mapDocumentType(request.getDocumentType()))
                .title(request.getTitle())
                .content(request.getContent())
                .payload(request.getPayload())
                .actionUrl(request.getActionUrl())
                .createdBy(request.getCreatedBy())
                .isSystem(request.getIsSystem() != null ? request.getIsSystem() : false)
                .degreeLevel(mapDegreeLevel(request.getDegreeLevel()))
                .masterTrack(mapMasterTrack(request.getMasterTrack()))
                .build();
    }

    public NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .audienceType(notification.getAudienceType())
                .audienceId(notification.getAudienceId())
                .type(notification.getType())
                .category(notification.getCategory())
                .documentType(notification.getDocumentType() != null
                        ? notification.getDocumentType().name()
                        : null)
                .title(notification.getTitle())
                .content(notification.getContent())
                .payload(notification.getPayload())
                .actionUrl(notification.getActionUrl())
                .createdBy(notification.getCreatedBy())
                .isSystem(notification.getIsSystem())
                .readAt(notification.getReadAt())
                .createdAt(notification.getCreatedAt())
                .isRead(notification.isRead())
                .build();
    }

    private DocumentType mapDocumentType(String documentType) {
        if (documentType == null || documentType.isBlank()) {
            return null;
        }
        try {
            return DocumentType.valueOf(documentType.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return DocumentType.OTHER;
        }
    }

    private DegreeLevel mapDegreeLevel(String degreeLevel) {
        if (degreeLevel == null || degreeLevel.isBlank()) {
            return null;
        }
        try {
            return DegreeLevel.valueOf(degreeLevel.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private MasterTrack mapMasterTrack(String masterTrack) {
        if (masterTrack == null || masterTrack.isBlank()) {
            return null;
        }
        try {
            return MasterTrack.valueOf(masterTrack.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
