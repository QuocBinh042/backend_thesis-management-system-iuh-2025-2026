package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.ScheduleStatus;
import vn.fit.iuh.thesis_service.constants.enums.TimeSlot;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleInfoResponse {

    private String id;
    private String committeeId;
    private LocalDate scheduledDate;
    private TimeSlot timeSlot;
    private ScheduleStatus status;
}
