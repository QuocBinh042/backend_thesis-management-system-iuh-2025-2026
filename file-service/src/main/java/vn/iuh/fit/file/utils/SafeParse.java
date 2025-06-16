package vn.iuh.fit.file.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import vn.iuh.fit.file.constants.ProgramEnum;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SafeParse.java
 * @date 6/13/2025 4:14 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Component
@Slf4j
@RequiredArgsConstructor
public class SafeParse {

    public static Long toLong(String s) {
        try {
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static Boolean toBoolean(String s) {
        if (s == null || s.isBlank()) return null;
        s = s.trim();
        if (s.equals("Nam")) return true;
        if (s.equals("Nữ")) return false;
        return null;
    }

    public static LocalDate toDate(String s) {
        try {
            return LocalDate.parse(s, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            return null;
        }
    }

    public static ProgramEnum toProgramEnum(String s) {
        if (s == null || s.isBlank()) return null;
        s = s.trim().toLowerCase();
        if (s.contains("thạc")) return ProgramEnum.MASTER;
        if (s.contains("tiến")) return ProgramEnum.DOCTORAL;
        return null;
    }

    private static String toFaculty(String s){
        if (s == null || s.isBlank()) return null;
        s = s.trim().toLowerCase();

        return null;
    }


    public void validateExcelContainsOnlyText(InputStream inputStream) {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;

                for (Cell cell : row) {
                    String formattedValue = formatter.formatCellValue(cell);
                    if (formattedValue == null || formattedValue.isBlank()) continue;

                    if (cell.getCellType() != CellType.STRING) {
                        throw new IllegalArgumentException(
                                "File Excel chứa ô không phải dạng văn bản tại dòng " + (row.getRowNum() + 1)
                                        + ", cột " + (cell.getColumnIndex() + 1)
                        );
                    }
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi đọc file Excel", e);
        }
    }

    public void importUsersFromExcel(InputStream inputStream) {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;

                String maHocVien = formatter.formatCellValue(row.getCell(0));
                String hoTen = formatter.formatCellValue(row.getCell(1));
                String ngaySinhStr = formatter.formatCellValue(row.getCell(2));
                String gioiTinhStr = formatter.formatCellValue(row.getCell(3));
                Boolean gioiTinh = toBoolean(gioiTinhStr);
                String email = formatter.formatCellValue(row.getCell(4));
                String programStr = formatter.formatCellValue(row.getCell(5));
                String facultyStr = formatter.formatCellValue(row.getCell(6));

                ProgramEnum program = toProgramEnum(programStr);



                String normalizedDate = normalizeDate(ngaySinhStr);



            }
        } catch (IOException e) {
            log.error("Error processing Excel file", e);
        }
    }

    private String normalizeDate(String dateStr) {
        try {
            DateTimeFormatter[] formatters = {
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                    DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                    DateTimeFormatter.ofPattern("yyyy/MM/dd"),
                    DateTimeFormatter.ISO_LOCAL_DATE
            };

            for (DateTimeFormatter formatter : formatters) {
                try {
                    LocalDate date = LocalDate.parse(dateStr, formatter);
                    return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
                } catch (DateTimeParseException ignored) {
                }
            }
            log.warn("Could not parse date: {}, defaulting to empty string", dateStr);
            return "";
        } catch (Exception e) {
            log.error("Error normalizing date: {}", dateStr, e);
            return "";
        }
    }

}
