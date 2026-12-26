package edu.sst.peertutoringexchange.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Trimming helpers shared by request DTO setters so Bean Validation checks trimmed values.
 */
final class DtoTrimUtils {

    private DtoTrimUtils() {
    }

    static String trim(String value) {
        return value == null ? null : value.trim();
    }

    static List<String> trimList(List<String> values) {
        if (values == null) {
            return null;
        }
        List<String> trimmed = new ArrayList<>(values.size());
        for (String value : values) {
            trimmed.add(value == null ? null : value.trim());
        }
        return trimmed;
    }
}
