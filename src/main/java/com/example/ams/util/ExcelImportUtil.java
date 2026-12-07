package com.example.ams.util;

import com.example.ams.dto.StudentRow;
import org.apache.poi.ss.usermodel.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Đọc file Excel/CSV import sinh viên.
 * Hỗ trợ tối đa 3 cột: username, fullName (tên), email (gmail).
 */
public final class ExcelImportUtil {

    private ExcelImportUtil() {
    }

    public static List<StudentRow> parse(InputStream file) throws IOException {
        byte[] data = file.readAllBytes();
        try {
            return parseWorkbook(new ByteArrayInputStream(data));
        } catch (Exception excel) {
            return parseCsv(new ByteArrayInputStream(data));
        }
    }

    private static final DataFormatter FORMATTER = new DataFormatter();

    /** Lấy giá trị chuỗi từ cell, trả về null nếu cell trống. */
    private static String cellStr(Cell c) {
        if (c == null) return null;
        String v = FORMATTER.formatCellValue(c).trim();
        return v.isEmpty() ? null : v;
    }

    private static List<StudentRow> parseWorkbook(InputStream in) throws Exception {
        List<StudentRow> rows = new ArrayList<>();
        try (Workbook wb = WorkbookFactory.create(in)) {
            Sheet s = wb.getSheetAt(0);
            boolean header = true;
            for (Row r : s) {
                if (header) {
                    header = false;
                    continue; // Bỏ qua dòng tiêu đề
                }
                String username = cellStr(r.getCell(0));
                String fullName = cellStr(r.getCell(1)); // Cột B: tên
                String email    = cellStr(r.getCell(2)); // Cột C: email/gmail

                // Bỏ qua dòng hoàn toàn trống
                if (username == null && fullName == null && email == null) continue;

                rows.add(new StudentRow(username, fullName, email));
            }
        }
        return rows;
    }

    private static List<StudentRow> parseCsv(InputStream in) throws IOException {
        List<StudentRow> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                String[] parts = line.split(",", -1);
                String username = parts.length > 0 ? parts[0].trim() : null;
                String fullName = parts.length > 1 ? parts[1].trim() : null;
                String email    = parts.length > 2 ? parts[2].trim() : null;

                if (username != null && username.isEmpty()) username = null;
                if (fullName != null && fullName.isEmpty()) fullName = null;
                if (email    != null && email.isEmpty())    email    = null;

                // Bỏ qua dòng hoàn toàn trống
                if (username == null && fullName == null && email == null) continue;

                rows.add(new StudentRow(username, fullName, email));
            }
        }
        return rows;
    }
}
