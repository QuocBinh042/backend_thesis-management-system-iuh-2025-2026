package vn.iuh.fit.notification_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iuh.fit.notification_service.dto.NotificationPageResponse;
import vn.iuh.fit.notification_service.enums.NotificationCategory;
import vn.iuh.fit.notification_service.enums.DocumentType;
import vn.iuh.fit.notification_service.enums.AudienceType;

public interface NotificationSearchService {
    
    NotificationPageResponse search(
            String searchText,
            NotificationCategory category,
            DocumentType documentType,
            AudienceType audienceType,
            String audienceId,
            String degreeLevel,
            String cohortId,
            Pageable pageable);
}





