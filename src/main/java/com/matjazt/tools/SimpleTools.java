package com.matjazt.tools;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

public class SimpleTools {

    private static final DateTimeFormatter DEFAULT_LOCAL_DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final DateTimeFormatter DEFAULT_LOCAL_DATE_TIME_FORMATTER_WITH_TIMEZONE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");

    private static final char[] ANONYMIZE_VOWELS = "aeiou".toCharArray();

    private static final char[] ANONYMIZE_CONSONANTS = "bcdfghjklmnpqrstvwxyz".toCharArray();

    public static String formatDefault(LocalDateTime timestamp) {
        return timestamp.format(DEFAULT_LOCAL_DATE_TIME_FORMATTER);
    }

    public static String formatDefaultWithTimeZone(LocalDateTime utcTimestamp, ZoneId zoneId) {
        ZonedDateTime utcZoned = utcTimestamp.atZone(ZoneOffset.UTC);
        ZonedDateTime localZoned = utcZoned.withZoneSameInstant(zoneId);
        return localZoned.format(DEFAULT_LOCAL_DATE_TIME_FORMATTER_WITH_TIMEZONE);
    }

    public static LocalDateTime convertTimeZone(
            LocalDateTime timestamp, ZoneId sourceZoneId, ZoneId targetZoneId) {
        ZonedDateTime sourceZoned = timestamp.atZone(sourceZoneId);
        ZonedDateTime targetZoned = sourceZoned.withZoneSameInstant(targetZoneId);
        return targetZoned.toLocalDateTime();
    }

    public static final JsonMapper OBJECT_MAPPER =
            JsonMapper.builder()
                    .findAndAddModules()
                    .enable(SerializationFeature.INDENT_OUTPUT)
                    .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                    .build();

    public static String toJson(Object obj) {
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JacksonException e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }

    /**
     * Gets a configuration value by checking environment variable first (derived from property
     * name), then system property, then default value.
     *
     * @param propertyName The property name (e.g., "svcwatchdog.udpPingInterval")
     * @param defaultValue The default value if neither env var nor property is set
     * @return The configuration value
     */
    public static String getConfigString(String propertyName, String defaultValue) {
        // Convert property name to environment variable name (e.g., svcwatchdog.udpPingInterval ->
        // SVCWATCHDOG_UDPPINGINTERVAL)
        String envVarName = propertyName.toUpperCase().replace('.', '_');
        String value = System.getenv(envVarName);
        if (value == null || value.isEmpty()) {
            value = System.getProperty(propertyName, defaultValue);
        }
        return value;
    }

    /**
     * Gets a Boolean configuration value by checking environment variable first (derived from
     * property name), then system property, then default value.
     *
     * @param propertyName The property name (e.g., "app.feature.enabled")
     * @param defaultValue The default value if neither env var nor property is set or parsing fails
     * @return The configuration value as Boolean
     */
    public static Boolean getConfigBoolean(String propertyName, Boolean defaultValue) {
        String stringValue = getConfigString(propertyName, null);
        if (stringValue == null) {
            return defaultValue;
        }
        try {
            return Boolean.parseBoolean(stringValue);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Gets an Integer configuration value by checking environment variable first (derived from
     * property name), then system property, then default value. Supports both decimal and
     * hexadecimal values (with 0x or 0X prefix).
     *
     * @param propertyName The property name (e.g., "app.timeout.seconds")
     * @param defaultValue The default value if neither env var nor property is set or parsing fails
     * @return The configuration value as Integer
     */
    public static Integer getConfigInteger(String propertyName, Integer defaultValue) {
        String stringValue = getConfigString(propertyName, null);
        if (stringValue == null) {
            return defaultValue;
        }
        try {
            // Check for hex prefix
            if (stringValue.startsWith("0x") || stringValue.startsWith("0X")) {
                return Integer.parseInt(stringValue.substring(2), 16);
            } else {
                return Integer.parseInt(stringValue);
            }
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Gets a Long configuration value by checking environment variable first (derived from property
     * name), then system property, then default value. Supports both decimal and hexadecimal values
     * (with 0x or 0X prefix).
     *
     * @param propertyName The property name (e.g., "app.maxSize.bytes")
     * @param defaultValue The default value if neither env var nor property is set or parsing fails
     * @return The configuration value as Long
     */
    public static Long getConfigLong(String propertyName, Long defaultValue) {
        String stringValue = getConfigString(propertyName, null);
        if (stringValue == null) {
            return defaultValue;
        }
        try {
            // Check for hex prefix
            if (stringValue.startsWith("0x") || stringValue.startsWith("0X")) {
                return Long.parseLong(stringValue.substring(2), 16);
            } else {
                return Long.parseLong(stringValue);
            }
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Gets a Double configuration value by checking environment variable first (derived from
     * property name), then system property, then default value.
     *
     * @param propertyName The property name (e.g., "app.threshold.percentage")
     * @param defaultValue The default value if neither env var nor property is set or parsing fails
     * @return The configuration value as Double
     */
    public static Double getConfigDouble(String propertyName, Double defaultValue) {
        String stringValue = getConfigString(propertyName, null);
        if (stringValue == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(stringValue);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /** Returns a trimmed string, or {@code null} if input is {@code null}. */
    public static String trimSafely(String value) {
        return value != null ? value.trim() : null;
    }

    /** Returns a trimmed string, or {@code defaultValue} if input is {@code null}. */
    public static String trimOrDefault(String value, String defaultValue) {
        return value == null ? defaultValue : value.trim();
    }

    /** Returns {@code true} if string is {@code null} or empty. */
    public static boolean isEmpty(String string) {
        return string == null || string.isEmpty();
    }

    /** Returns {@code true} if string is {@code null}, empty, or only whitespace. */
    public static boolean isBlank(String string) {
        if (isEmpty(string)) {
            return true;
        } else {
            for (int i = 0; i < string.length(); ++i) {
                if (!Character.isWhitespace(string.charAt(i))) {
                    return false;
                }
            }
            return true;
        }
    }

    public static boolean isIdentifierSafe(String string) {
        if (string == null) {
            return false;
        }
        if (isEmpty(string)) {
            return true;
        }
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c >= '0' && c <= '9') {
                continue;
            }
            if (c >= 'A' && c <= 'Z') {
                continue;
            }
            if (c >= 'a' && c <= 'z') {
                continue;
            }
            if (c == '-' || c == '_' || c == '.') {
                continue;
            }

            return false;
        }
        return true;
    }

    /** Returns {@code defaultValue} when input is {@code null}, otherwise input value. */
    public static String defaultIfNull(String value, String defaultValue) {
        return value == null ? defaultValue : value;
    }

    public static String shortExceptionText(Exception e) {
        if (e == null) {
            return "null exception";
        }

        return defaultIfNull(e.getMessage(), e.getClass().getSimpleName());
    }

    public static Exception wrapException(String phase, Exception e) {
        String message = "Error in phase " + phase + ": " + SimpleTools.shortExceptionText(e);

        return switch (e) {
            case IllegalArgumentException ex -> new IllegalArgumentException(message, ex);
            case IllegalStateException ex -> new IllegalStateException(message, ex);
            case NoSuchElementException ex -> new NoSuchElementException(message, ex);
            case org.springframework.web.servlet.resource.NoResourceFoundException ex ->
                    new NoSuchElementException(message, ex);
            case org.springframework.dao.DataIntegrityViolationException ex ->
                    new IllegalArgumentException(message, ex);
            case AccessDeniedException ex -> new AccessDeniedException(message, ex);
            default -> new RuntimeException(message, e);
        };
    }

    /**
     * Truncates message to fit database column length.
     *
     * @param txt the text to truncate
     * @param maxLength the maximum length of the text
     * @return truncated text if needed
     */
    public static String safeTruncate(String txt, int maxLength) {
        if (txt == null) {
            return "";
        }
        if (txt.length() > maxLength) {
            return txt.substring(0, maxLength - 3) + "...";
        }
        return txt;
    }

    public static BigDecimal safeRound(BigDecimal value, int scale) {
        if (value == null) {
            return null;
        }
        return value.setScale(scale, RoundingMode.HALF_UP).stripTrailingZeros();
    }

    public static boolean isNumericString(String str, int minLength, int maxLength) {
        if (str == null || str.length() < minLength || str.length() > maxLength) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    public static String toHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Creates deterministic pseudo-words for each input word using a case-insensitive SHA-256 hash.
     *
     * <p>Words are split by whitespace, comma, or dot. Output separators are normalized to single
     * spaces.
     */
    public static String anonymizeDeterministicWords(String input, int minLength, int maxLength) {
        if (input == null) {
            return null;
        }
        if (minLength <= 0 || maxLength < minLength) {
            throw new IllegalArgumentException(
                    "Invalid anonymization length range: minLength="
                            + minLength
                            + ", maxLength="
                            + maxLength);
        }

        String trimmedInput = input.trim();
        if (trimmedInput.isEmpty()) {
            return "";
        }

        String[] words = trimmedInput.split("[\\s,.]+");
        List<String> anonymizedWords = new ArrayList<>(words.length);
        for (String word : words) {
            if (!word.isEmpty()) {
                anonymizedWords.add(anonymizeDeterministicWord(word, minLength, maxLength));
            }
        }

        return String.join(" ", anonymizedWords);
    }

    private static String anonymizeDeterministicWord(String word, int minLength, int maxLength) {
        String normalizedWord = word.toLowerCase(Locale.ROOT);
        byte[] hash = sha256Bytes(normalizedWord);

        int lengthRange = maxLength - minLength + 1;
        int outputLength = minLength + (Byte.toUnsignedInt(hash[0]) % lengthRange);
        boolean startWithVowel = (Byte.toUnsignedInt(hash[1]) & 1) == 0;

        StringBuilder sb = new StringBuilder(outputLength);
        for (int i = 0; i < outputLength; i++) {
            char[] alphabet =
                    ((i + (startWithVowel ? 0 : 1)) % 2 == 0)
                            ? ANONYMIZE_VOWELS
                            : ANONYMIZE_CONSONANTS;
            int hashIndex = (2 + i) % hash.length;
            int alphabetIndex = Byte.toUnsignedInt(hash[hashIndex]) % alphabet.length;
            char nextChar = alphabet[alphabetIndex];
            if (i == 0) {
                nextChar = Character.toUpperCase(nextChar);
            }
            sb.append(nextChar);
        }

        return sb.toString();
    }

    private static byte[] sha256Bytes(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return md.digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }

    public static boolean arrayContainsString(String[] array, String element) {
        return array != null && element != null && Arrays.stream(array).anyMatch(element::equals);
    }

    public static String getLocalHostname() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception ex) {
        }

        try {
            return java.net.InetAddress.getLocalHost().getCanonicalHostName();
        } catch (Exception ex) {
        }

        try {
            return java.net.InetAddress.getLocalHost().getHostAddress();
        } catch (Exception ex) {
        }

        return "UNKNOWN_HOST";
    }

    public static void checkTransactionStatus(boolean expectedStatus) {
        boolean actual = TransactionSynchronizationManager.isActualTransactionActive();

        if (actual != expectedStatus) {
            String msg =
                    expectedStatus
                            ? "Expected an active transaction, but none exists"
                            : "Expected no active transaction, but one is active";

            throw new IllegalStateException(msg);
        }
    }

    public static long monotonicMillis() {
        return System.nanoTime() / 1_000_000L;
    }
}
