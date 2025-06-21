package vn.fit.iuh.thesis_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.domain.value.MilestoneConfig;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramEntryDto {
    private String programVersionId;
    private MilestoneConfig milestoneConfig;
}
