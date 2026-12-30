package com.hrcommunication.util;

import com.hrcommunication.exception.ApiException;

import java.nio.charset.StandardCharsets;

/** Small helpers for text that users type. */
public final class Texts {

    private static final int BCRYPT_MAX_BYTES = 72;

    private Texts() {
    }

    /** Removes outer spaces and turns empty text into null. */
    public static String emptyToNull(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }

    public static void checkPassword(String field, String password) {
        boolean valid = password.length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES
                && password.chars().anyMatch(Character::isLetter)
                && password.chars().anyMatch(Character::isDigit);
        if (!valid) {
            throw ApiException.invalidField(field, "Use 8 to 72 characters with at least one letter and one digit");
        }
    }
}
