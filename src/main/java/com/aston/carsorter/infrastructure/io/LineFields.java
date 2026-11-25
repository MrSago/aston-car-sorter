// Общие операции с полями строкового формата, разделёнными точкой с запятой.
package com.aston.carsorter.infrastructure.io;

import com.aston.carsorter.domain.ValidationException;

public final class LineFields {

    public static final String SEPARATOR = ";";

    private LineFields() {}

    public static String[] split(String line, int expected) {
        String[] fields = line.split(SEPARATOR, -1);
        if (fields.length != expected) {
            throw new ValidationException(
                    "line", "Ожидается полей через \";\": " + expected + ", получено: " + fields.length);
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].strip();
        }
        return fields;
    }

    public static int parseInt(String value, String field, String label) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new ValidationException(field, label + " - не целое число: \"" + value + "\"");
        }
    }

    public static String join(String... values) {
        return String.join(SEPARATOR, values);
    }
}
