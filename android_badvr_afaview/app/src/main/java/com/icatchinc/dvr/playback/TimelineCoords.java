package com.icatchinc.dvr.playback;

import java.util.Locale;

/**
 * Pure pixel ↔ time arithmetic for the playback timeline. Extracted from
 * {@link com.icatchinc.dvr.Handlers.PlaybackControlHandler} so the conversion
 * (and the integer truncation that goes with it) can be unit-tested without
 * a View / MotionEvent.
 *
 * The timeline is laid out as:
 *   [mXOfStartingTime ............................. mXOfStartingTime + 86400 * pxPerSec]
 * where each second of recording occupies {@code pxPerSec} pixels. A pointer
 * at screen-x = leftMargin maps to a (h, m, s) tuple via the offset from
 * {@code mXOfStartingTime}.
 */
public final class TimelineCoords {

    private TimelineCoords() {}

    /**
     * @param leftMarginPx     pointer left margin in pixels (already clamped to bottom_line range)
     * @param startingXPx      mXOfStartingTime — left edge of the timeline range
     * @param pxPerSec         mOneDistanceOfSecond
     * @return {hour, minute, second} for the pointer position. Caller is
     *         responsible for clamping; this function trusts its inputs.
     *         If {@code pxPerSec <= 0} returns {0,0,0}.
     */
    public static int[] pixelToHms(float leftMarginPx, int startingXPx, float pxPerSec) {
        if (pxPerSec <= 0f) return new int[]{0, 0, 0};
        float distancePx = leftMarginPx - startingXPx;
        if (distancePx < 0) distancePx = 0;
        float allSeconds = distancePx / pxPerSec;
        int totalSec = (int) allSeconds; // truncate, matches old behaviour
        int hour = totalSec / 3600;
        int minute = (totalSec / 60) % 60;
        int second = totalSec % 60;
        return new int[]{hour, minute, second};
    }

    /**
     * Inverse of {@link #pixelToHms}: compute the pointer left-margin for a
     * given clock time within a zoomed window starting at {@code startMin}
     * (minute-of-day, 0..1440).
     *
     * @return startingXPx + (currentSeconds - startSeconds) * pxPerSec
     */
    /** Zero-padded "HH:MM:SS" clock label. */
    public static String formatClock(int hour, int minute, int second) {
        return String.format(Locale.US, "%02d:%02d:%02d", hour, minute, second);
    }

    /** Zero-padded "YYYY-MM-DD" ISO date label. */
    public static String formatDate(int year, int month1Based, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, day);
    }

    public static int hmsToPixel(int hour, int minute, int second,
                                 int startMin, int startingXPx, float pxPerSec) {
        int currentSeconds = hour * 3600 + minute * 60 + second;
        int startSeconds = startMin * 60;
        float offsetSeconds = currentSeconds - startSeconds;
        return Math.round(startingXPx + (offsetSeconds * pxPerSec));
    }
}
