package vn.fit.iuh.thesis_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.domain.value.StageTiming;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramEntryDto {
    private String programVersionId;
    private Map<String, StageTiming> stageTimings;
}
