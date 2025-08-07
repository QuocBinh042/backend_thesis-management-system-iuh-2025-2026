package vn.fit.iuh.thesis_service.dtos.request.academic;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortCreateRequest.java
 * @date 6/22/2025 6:42 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CohortCreateRequest {

   @NotBlank(message = "Tên niên khóa không được để trống")
   private String name;

   @NotNull(message = "Năm tuyển sinh không được để trống")
   @Min(value = 1900, message = "Năm tuyển sinh không hợp lệ")
   private Integer intakeYear;

   @NotNull(message = "Năm tốt nghiệp không được để trống")
   @Min(value = 1900, message = "Năm tốt nghiệp không hợp lệ")
   private Integer graduationYear;

   @NotNull(message = "Bậc học không được để trống")
   private DegreeLevel degreeLevel;

   private CohortStatus status;

   @AssertTrue(message = "Năm tốt nghiệp phải lớn hơn năm tuyển sinh")
   public boolean isYearRangeValid() {
      if (intakeYear == null || graduationYear == null) {
         return true;
      }
      return graduationYear > intakeYear;
   }
}
