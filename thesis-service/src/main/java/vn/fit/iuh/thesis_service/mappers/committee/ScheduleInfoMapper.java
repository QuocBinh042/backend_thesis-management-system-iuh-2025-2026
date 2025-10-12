package vn.fit.iuh.thesis_service.mappers.committee;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.committee.ScheduleInfo;
import vn.fit.iuh.thesis_service.dtos.request.committee.ScheduleInfoCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.ScheduleInfoUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.ScheduleInfoResponse;

@Mapper(componentModel = "spring")
public interface ScheduleInfoMapper {

    @Mapping(target = "id", ignore = true)
    ScheduleInfo toEntity(ScheduleInfoCreateRequest request);

    ScheduleInfoResponse toResponse(ScheduleInfo entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget ScheduleInfo entity, ScheduleInfoUpdateRequest request);
}
