package vn.iuh.fit.notification_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.DocumentType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;
import vn.iuh.fit.notification_service.enums.DegreeLevel;
import vn.iuh.fit.notification_service.enums.MasterTrack;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationSearchRequest {
    private String searchText;
    private NotificationCategory category;
    private DocumentType documentType;
    private AudienceType audienceType;
    private String audienceId;
    private DegreeLevel degreeLevel;
    private MasterTrack masterTrack;
    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortDirection;
}

