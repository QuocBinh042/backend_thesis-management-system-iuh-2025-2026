package vn.fit.iuh.thesis_service.domain.academic;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Cohort.java
 * @date 6/6/2025 10:43 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "cohorts")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Cohort {
    @Id
    private String id;

    @NotBlank(message = "Tên niên khóa không được để trống")
    private String name;

    @NotNull(message = "Trạng thái niên khóa không được để trống")
    private CohortStatus status;

    @NotNull(message = "Năm tuyển sinh không được để trống")
    @Min(value = 1900, message = "Năm tuyển sinh không hợp lệ")
    @Field(name = "intake_year")
    private Integer intakeYear;

    @NotNull(message = "Năm tốt nghiệp không được để trống")
    @Field(name = "graduation_year")
    private Integer graduationYear;

    @NotNull(message = "Batch không được để trống")
    private Integer batch;

    @Valid
    @Field(name = "program_version_info")
    private List<ProgramVersionInfo> programVersionInfo;

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;

}
