package com.icatchinc.dvr;

import java.util.HashMap;
import java.util.Map;

/**
 * Spec 3.1: 通知頻率限制
 *
 * Per-(device, channel, category) rate limiter. After a notification is
 * delivered, subsequent notifications of the same key are suppressed for a
 * category-specific cool-down window:
 *
 * <ul>
 *   <li>HUMAN: 30 seconds</li>
 *   <li>MOTION / ABNORMAL / OTHER: 60 seconds</li>
 * </ul>
 *
 * Pure logic: caller supplies the clock via {@code nowMs}, so unit tests
 * never touch {@code System.currentTimeMillis()}. Thread-safe for the
 * single-threaded FCM callback path.
 */
public final class NotificationThrottle {

    public static final long HUMAN_WINDOW_MS = 30_000L;
    public static final long DEFAULT_WINDOW_MS = 60_000L;

    private final Map<String, Long> lastDeliveredMs = new HashMap<>();

    /**
     * @return true if this notification should be dropped as a duplicate
     *         inside the cool-down window. A false return also <em>records</em>
     *         the delivery — callers must not call this twice per event.
     */
    public boolean shouldDrop(long dvrId, int channel,
                              EventTypeClassifier.Category category,
                              long nowMs) {
        String key = dvrId + ":" + channel + ":" + category.name();
        Long last = lastDeliveredMs.get(key);
        long window = windowFor(category);
        if (last != null && nowMs - last < window) {
            return true;
        }
        lastDeliveredMs.put(key, nowMs);
        return false;
    }

    static long windowFor(EventTypeClassifier.Category cat) {
        return cat == EventTypeClassifier.Category.HUMAN
                ? HUMAN_WINDOW_MS : DEFAULT_WINDOW_MS;
    }

    /** Clear all throttle state (e.g. when the user toggles off-then-on). */
    public void clear() {
        lastDeliveredMs.clear();
    }
}
