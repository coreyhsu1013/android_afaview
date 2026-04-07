package com.icatchinc.dvr.playback;

/**
 * Pure logic for "jump to previous/next recording segment". Extracted from
 * {@link com.icatchinc.dvr.Handlers.PlaybackControlHandler#jumpToAdjacentSegment}
 * so the wrap-around behaviour can be unit-tested without the DVR SDK
 * (TimeSpan / mTimelineAdapter).
 *
 * Spans are represented as their start time in minute-of-day (0..1439). The
 * caller is responsible for converting TimeSpan[] → int[] and feeding the
 * result back into a seek.
 */
public final class SegmentJump {

    private SegmentJump() {}

    /**
     * @param spanMinutes   span start times in minute-of-day; assumed sorted ascending.
     *                      May be null or empty.
     * @param currentMinute current playback time in minute-of-day
     * @param forward       true = next segment after current, false = prev
     * @return the index into {@code spanMinutes} to seek to, or -1 if no spans.
     *         Wraps: forward past the last → 0; backward past the first → last.
     */
    public static int pickAdjacent(int[] spanMinutes, int currentMinute, boolean forward) {
        if (spanMinutes == null || spanMinutes.length == 0) return -1;
        if (forward) {
            for (int i = 0; i < spanMinutes.length; i++) {
                if (spanMinutes[i] > currentMinute) return i;
            }
            return 0; // wrap to first
        } else {
            for (int i = spanMinutes.length - 1; i >= 0; i--) {
                if (spanMinutes[i] < currentMinute) return i;
            }
            return spanMinutes.length - 1; // wrap to last
        }
    }
}
