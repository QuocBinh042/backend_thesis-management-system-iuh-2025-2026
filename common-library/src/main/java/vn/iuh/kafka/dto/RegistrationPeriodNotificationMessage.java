package vn.iuh.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationPeriodNotificationMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private String registrationPeriodId;
    private String registrationPeriodName;
    private String eventType;
    private String majorId;
    private String cohortId;
    private String masterTrack;
    private Instant startDate;
    private Instant endDate;
    private List<String> studentIds;
    private List<String> instructorIds;
    private UUID createdBy;
    private Instant timestamp;
}

