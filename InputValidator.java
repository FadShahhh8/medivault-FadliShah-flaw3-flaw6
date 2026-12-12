package com.medivault.pacs;

import java.util.regex.Pattern;

/** Whitelist validation: accept only what is known-good, reject everything else. */
public final class InputValidator {
    private static final Pattern STUDY_ID = Pattern.compile("^[A-Za-z0-9._-]{1,64}$");

    private InputValidator() {}

    public static String requireStudyId(String raw) {
        if (raw == null || !STUDY_ID.matcher(raw).matches()) {
            throw new IllegalArgumentException("Invalid study id");
        }
        return raw;
    }
}