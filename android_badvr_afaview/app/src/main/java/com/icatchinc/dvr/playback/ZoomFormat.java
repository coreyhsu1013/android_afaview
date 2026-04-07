package com.icatchinc.dvr.playback;

/**
 * Pure helpers for the playback zoom UI: label rendering and the
 * pixels-per-second computation. Extracted from PlaybackControlHandler so
 * the formatting and arithmetic can be unit tested without a View.
 */
public final class ZoomFormat {

    private ZoomFormat() {}

    /**
     * Format a zoom level for the on-screen badge.
     * Whole-hour windows render as "{H}H"; smaller windows render as "{M}M".
     * 1440-min full day → "24H".
     */
    public static String label(int visibleMinutes) {
        if (visibleMinutes >= 60 && visibleMinutes % 60 == 0) {
            return (visibleMinutes / 60) + "H";
        }
        return visibleMinutes + "M";
    }

    /**
     * Compute pixels-per-second for a zoomed window. Returns 0 if the input
     * is degenerate (no usable width or no visible time) — caller should
     * fall back to a layout-pass retry.
     */
    public static float pxPerSecond(int bottomLineWidthPx, int leftMarginPx,
                                    int rightMarginPx, int visibleMinutes) {
        float usableWidth = bottomLineWidthPx - leftMarginPx - rightMarginPx;
        float totalSecondsVisible = visibleMinutes * 60f;
        if (usableWidth <= 0f || totalSecondsVisible <= 0f) return 0f;
        return usableWidth / totalSecondsVisible;
    }
}
