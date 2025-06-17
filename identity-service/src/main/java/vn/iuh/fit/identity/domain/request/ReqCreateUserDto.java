package vn.iuh.fit.identity.domain.request;

import jakarta.validation.constraints.*;
import lombok.*;
import vn.iuh.fit.identity.constants.ProgramEnum;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReqCreateUserDto.java
 * @date 6/13/2025 11:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReqCreateUserDto {
    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(min = 8, max = 8, message = "Tên đăng nhập phải đúng 8 ký tự")
    private String username;

    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    private String email;

    @NotNull(message = "Ngày sinh không được để trống")
    @Past(message = "Ngày sinh phải là ngày trong quá khứ")
    private LocalDate dateOfBirth;

    @NotNull(message = "Giới tính không được để trống")
    private Boolean gender;

    @NotNull(message = "Chương trình học không được để trống")
    private ProgramEnum program;

    @NotNull(message = "Tên khoa không được để trống")
    private String facultyName;

    @NotNull(message = "Năm khóa học không được để trống")
    private String cohortName;

    @NotBlank(message = "Tên lớp không được để trống")
    @Size(min = 1, max = 50, message = "Tên lớp phải từ 1 đến 50 ký tự")
    private String className;
}
