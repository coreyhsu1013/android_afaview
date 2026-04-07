package com.icatchinc.dvr;

import java.util.Locale;

/**
 * Pure keyword-based classifier for FCM alert text. The DVR firmware does not
 * yet expose an explicit eventType field, so we infer the category from the
 * human-readable alert string. Used by {@link NotificationFilter} for
 * per-category mute, and by future UI for color/icon hinting.
 *
 * Categories deliberately mirror the customer-requirements wording:
 *   人形 / Motion / Abnormal / Other.
 */
public final class EventTypeClassifier {

    public enum Category {
        HUMAN,
        MOTION,
        ABNORMAL,
        OTHER
    }

    private EventTypeClassifier() {}

    /**
     * @param alert raw alert/title text from the FCM payload, may be null.
     * @return inferred category. Null/empty input → OTHER.
     */
    public static Category classify(String alert) {
        if (alert == null) return Category.OTHER;
        String s = alert.toLowerCase(Locale.US);
        if (s.isEmpty()) return Category.OTHER;
        // Order matters: human is a specialised motion subtype, check first.
        if (s.contains("human") || s.contains("person") || s.contains("people")
                || alert.contains("人形") || alert.contains("人")) {
            return Category.HUMAN;
        }
        if (s.contains("abnormal") || s.contains("alarm") || s.contains("error")
                || s.contains("disconnect") || s.contains("offline")
                || alert.contains("異常") || alert.contains("警報") || alert.contains("離線")) {
            return Category.ABNORMAL;
        }
        if (s.contains("motion") || s.contains("move") || s.contains("detect")
                || alert.contains("移動") || alert.contains("偵測")) {
            return Category.MOTION;
        }
        return Category.OTHER;
    }
}
