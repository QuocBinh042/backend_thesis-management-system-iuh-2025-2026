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
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;
import vn.iuh.fit.notification_service.mapper.NotificationMapper;
import vn.iuh.fit.notification_service.repository.NotificationRepository;
import vn.iuh.fit.notification_service.service.NotificationService;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    
    @Override
    @Transactional
    public NotificationResponse create(NotificationCreateRequest request) {
        log.info("Creating notification: type={}, audienceType={}, audienceId={}", 
                request.getType(), request.getAudienceType(), request.getAudienceId());
        
        Notification notification = notificationMapper.toEntity(request);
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
