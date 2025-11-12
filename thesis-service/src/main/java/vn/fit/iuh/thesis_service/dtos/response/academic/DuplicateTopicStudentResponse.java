package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateTopicStudentResponse {
    private TopicResponse topic;
    private List<StudentInfoResponse> students;
}

