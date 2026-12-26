package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Shared validation, normalization, and pagination helpers for service implementations.
 */
final class ServiceUtils {

    static final int MIN_TEXT_SHORT = 2;
    static final int MAX_TEXT_SHORT = 100;
    static final int MIN_TEXT_LONG = 5;
    static final int MAX_TEXT_LONG = 1000;
    static final int MAX_EMAIL_LENGTH = 254;
    static final int MAX_TAGS = 10;
    static final int MIN_TAG_LENGTH = 1;
    static final int MAX_TAG_LENGTH = 40;
    static final int MAX_PAGE_SIZE = 100;

    private ServiceUtils() {
    }

    static String requireText(String value, String fieldName, int minLength, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(
                    "Invalid request",
                    Map.of(fieldName, fieldName + " must not be blank")
            );
        }
        String trimmed = value.trim();
        if (trimmed.length() < minLength || trimmed.length() > maxLength) {
            throw new InvalidRequestException(
                    "Invalid request",
                    Map.of(fieldName, fieldName + " must be between " + minLength + " and " + maxLength + " characters")
            );
        }
        return trimmed;
    }

    static String requireEmail(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(
                    "Invalid request",
                    Map.of("email", "Email must not be blank")
            );
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_EMAIL_LENGTH) {
            throw new InvalidRequestException(
                    "Invalid request",
                    Map.of("email", "Email must be at most " + MAX_EMAIL_LENGTH + " characters")
            );
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    static String requireValidSearchTag(String tag) {
        return requireText(tag, "tag", MIN_TAG_LENGTH, MAX_TAG_LENGTH);
    }

    static Set<String> normalizeTags(Collection<String> rawTags, String fieldName) {
        if (rawTags == null) {
            throw new InvalidRequestException(
                    "Invalid request",
                    Map.of(fieldName, fieldName + " must not be null")
            );
        }
        if (rawTags.size() > MAX_TAGS) {
            throw new InvalidRequestException(
                    "Invalid request",
                    Map.of(fieldName, fieldName + " must contain at most " + MAX_TAGS + " tags")
            );
        }
        Map<String, String> deduplicated = new LinkedHashMap<>();
        int index = 0;
        for (String rawTag : rawTags) {
            if (rawTag == null || rawTag.isBlank()) {
                throw new InvalidRequestException(
                        "Invalid request",
                        Map.of(fieldName + "[" + index + "]", "Tag must not be blank")
                );
            }
            String trimmed = rawTag.trim();
            if (trimmed.length() < MIN_TAG_LENGTH || trimmed.length() > MAX_TAG_LENGTH) {
                throw new InvalidRequestException(
                        "Invalid request",
                        Map.of(fieldName + "[" + index + "]", "Tag must be between " + MIN_TAG_LENGTH + " and " + MAX_TAG_LENGTH + " characters")
                );
            }
            deduplicated.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
            index++;
        }
        return new LinkedHashSet<>(deduplicated.values());
    }

    static void requirePositiveId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException(
                    "Invalid request",
                    Map.of(fieldName, fieldName + " must be a positive integer")
            );
        }
    }

    static Pageable buildPageable(int page, int size) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (page < 0) {
            errors.put("page", "Page index must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            errors.put("size", "Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!errors.isEmpty()) {
            throw new InvalidRequestException("Invalid pagination parameters", errors);
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    static boolean isFirstPage(Page<?> resultPage) {
        return resultPage.getTotalElements() == 0 || resultPage.isFirst();
    }

    static boolean isLastPage(Page<?> resultPage) {
        return resultPage.getTotalElements() == 0 || resultPage.isLast();
    }

    static void throwIfExplicitNulls(Map<String, String> nullErrors) {
        if (!nullErrors.isEmpty()) {
            throw new InvalidRequestException("Explicit null is not allowed for required fields", nullErrors);
        }
    }
}
