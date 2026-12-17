package company.tap.gosellapi.internal.utils;

import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Removes sensitive portions of Tap secret keys before text leaves the SDK through logs or
 * error messages.
 */
public final class SecretKeyMasker {
    private static final int VISIBLE_CHARACTER_COUNT = 4;
    private static final Pattern SECRET_KEY_PATTERN = Pattern.compile(
            "(?i)\\b(sk_(?:(?:live|test)_)?)([a-z0-9][a-z0-9_-]*)"
    );

    private SecretKeyMasker() {
    }

    /**
     * Keeps the key type plus the first and last four secret characters visible. Keys whose
     * secret portion is eight characters or shorter are masked completely to avoid exposing the
     * whole value.
     */
    @Nullable
    public static String mask(@Nullable String value) {
        if (value == null) {
            return value;
        }

        Matcher matcher = SECRET_KEY_PATTERN.matcher(value);
        StringBuffer maskedValue = new StringBuffer();
        while (matcher.find()) {
            String secret = matcher.group(2);
            String replacement = matcher.group(1) + maskSecret(secret);
            matcher.appendReplacement(maskedValue, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(maskedValue);
        return maskedValue.toString();
    }

    private static String maskSecret(String secret) {
        if (secret.length() <= VISIBLE_CHARACTER_COUNT * 2) {
            return repeatMask(secret.length());
        }

        int hiddenCharacterCount = secret.length() - VISIBLE_CHARACTER_COUNT * 2;
        return secret.substring(0, VISIBLE_CHARACTER_COUNT)
                + repeatMask(hiddenCharacterCount)
                + secret.substring(secret.length() - VISIBLE_CHARACTER_COUNT);
    }

    private static String repeatMask(int count) {
        StringBuilder mask = new StringBuilder(count);
        for (int index = 0; index < count; index++) {
            mask.append('*');
        }
        return mask.toString();
    }
}
