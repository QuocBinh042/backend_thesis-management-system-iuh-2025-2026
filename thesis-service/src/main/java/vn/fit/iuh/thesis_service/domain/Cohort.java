package vn.fit.iuh.thesis_service.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.domain.value.ProgramEntry;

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
public class Cohort extends Auditable {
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

    @NotEmpty(message = "Phải có ít nhất một chương trình cho niên khóa")
    @Valid
    @Field("program_entries")
    private List<ProgramEntry> programEntries;

    @AssertTrue(message = "Năm tốt nghiệp phải lớn hơn năm tuyển sinh")
    public boolean isGraduationAfterIntake() {
        if (intakeYear == null || graduationYear == null) {
            return true;
        }
        return graduationYear > intakeYear;
    }
}
