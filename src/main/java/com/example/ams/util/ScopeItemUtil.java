package com.example.ams.util;

import java.util.Arrays;
import java.util.List;

public final class ScopeItemUtil {

    private ScopeItemUtil() {}

    /** HuyLQ update: Kiem tra cac muc nhap va ghep vao cot noi dung hien co */
    public static String join(String[] values, String label, int maximum) {
        if (values == null || values.length == 0) return null;
        if (values.length > 50) throw new IllegalArgumentException(label + " cannot contain more than 50 items.");
        if (values.length == 1 && (values[0] == null || values[0].isBlank())) return null;
        for (String value : values) {
            if (value == null || value.isBlank()) throw new IllegalArgumentException(
                "Enter text for each " + label + " item or remove the empty item."
            );
            if (value.contains("\n") || value.contains("\r")) throw new IllegalArgumentException(
                "Each " + label + " item must be on one line."
            );
        }
        String result = String.join("\n", Arrays.stream(values).map(String::trim).toList());
        if (result.length() > maximum) throw new IllegalArgumentException(
            label + " cannot exceed " + maximum + " characters in total."
        );
        return result;
    }

    /** HuyLQ update: Tach noi dung cu thanh cac muc de hien thi lai tren form */
    public static List<String> split(Object value) {
        return value == null || value.toString().isBlank()
            ? List.of("")
            : Arrays.stream(value.toString().split("\\R"))
                  .filter(item -> !item.isBlank())
                  .toList();
    }
}
