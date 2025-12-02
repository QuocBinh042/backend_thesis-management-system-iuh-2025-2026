package vn.fit.iuh.thesis_service.mappers.committee;

import org.mapstruct.Mapper;
import vn.fit.iuh.thesis_service.domain.committee.AvailableSchedule;
import vn.fit.iuh.thesis_service.dtos.request.committee.AvailableScheduleRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.AvailableScheduleResponse;

@Mapper(componentModel = "spring")
public interface AvailableScheduleMapper {
    AvailableSchedule toEntity(AvailableScheduleRequest request);
    AvailableScheduleResponse toResponse(AvailableSchedule entity);
}

