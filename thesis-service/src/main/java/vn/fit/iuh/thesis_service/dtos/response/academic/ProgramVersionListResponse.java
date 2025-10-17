package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramVersionListResponse {
    private String id;
    private String name;
    private String programName;
    private MasterTrack track;
    private DegreeLevel degreeLevel;
    private boolean active;
    private String regulationDocument;
    private Instant createdAt;
}


