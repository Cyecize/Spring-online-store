package com.cyecize.skatefixers.areas.googleDrive.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ImageIdExtractor {

    public static final String LINK_FORMAT = "https://lh3.googleusercontent.com/d/%s";

    private static final Pattern LH3_PATTERN = Pattern.compile("lh3\\.googleusercontent\\.com/d/([A-Za-z0-9_-]+)");
    private static final Pattern LEGACY_ID_PATTERN = Pattern.compile("[?&]id=([A-Za-z0-9_-]+)");

    public static String setFormat(String id) {
        return String.format(LINK_FORMAT, id);
    }

    public static String extractId(String link) {
        if (link == null) return "";
        Matcher lh3Matcher = LH3_PATTERN.matcher(link);
        if (lh3Matcher.find()) {
            return lh3Matcher.group(1);
        }
        Matcher legacyMatcher = LEGACY_ID_PATTERN.matcher(link);
        if (legacyMatcher.find()) {
            return legacyMatcher.group(1);
        }
        return "";
    }
}
