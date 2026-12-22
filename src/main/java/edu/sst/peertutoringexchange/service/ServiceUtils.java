package edu.sst.peertutoringexchange.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Shared validation and normalization helpers for service implementations.
 */
final class ServiceUtils {

    private ServiceUtils() {
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    static String requireNonBlankSearchTag(String tag) {
        return requireNonBlank(tag, "Tag");
    }

    static Set<String> normalizeTags(Collection<String> rawTags) {
        if (rawTags == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags must not be null");
        }
        Map<String, String> deduplicated = new LinkedHashMap<>();
        for (String rawTag : rawTags) {
            String trimmed = requireNonBlank(rawTag, "Tag");
            deduplicated.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
        }
        return new LinkedHashSet<>(deduplicated.values());
    }
}
