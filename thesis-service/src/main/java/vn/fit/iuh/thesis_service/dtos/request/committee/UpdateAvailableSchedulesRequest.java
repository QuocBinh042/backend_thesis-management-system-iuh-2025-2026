package vn.fit.iuh.thesis_service.dtos.request.committee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAvailableSchedulesRequest {
    private List<AvailableScheduleRequest> availableSchedules;
}
