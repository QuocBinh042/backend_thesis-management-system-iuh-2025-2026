package vn.iuh.fit.file.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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
        s = s.trim().toLowerCase();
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

}
