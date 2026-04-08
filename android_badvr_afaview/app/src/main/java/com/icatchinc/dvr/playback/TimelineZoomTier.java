package com.icatchinc.dvr.playback;

/**
 * Spec 1.1.1 three-tier timeline structure.
 *
 * <pre>
 *   L1  整天總覽    24h              1h   刻度
 *   L2  比例尺      1 ~ 4h           5m   刻度
 *   L3  秒級操作軸  <= 30m           1s   刻度
 * </pre>
 *
 * Classifies a visible-minutes value into its tier. The breakpoints follow
 * the spec:
 * <ul>
 *   <li>{@code >= 1440}  → L1 (full-day only)</li>
 *   <li>{@code [60, 240]} → L2 (1-4 hours)</li>
 *   <li>{@code (0, 30]}   → L3 (30 minutes or less)</li>
 * </ul>
 *
 * The band between 30 and 60 minutes, and between 240 and 1440, is not
 * defined by the spec; we clamp such values to the nearest adjacent tier
 * (L3 for &lt;60, L2 for &lt;=720, L1 otherwise) so the caller never sees an
 * {@code UNKNOWN} state during an animated zoom.
 */
public enum TimelineZoomTier {
    L1, // 24 hour overview
    L2, // 1-4 hour range
    L3; // seconds-level operation axis, <= 30 min

    public static TimelineZoomTier classify(int visibleMinutes) {
        if (visibleMinutes >= 1440) return L1;
        if (visibleMinutes >= 720)  return L1;   // clamp 720..1439 → L1
        if (visibleMinutes >= 60)   return L2;   // 60..719 → L2 (spec: 60..240 canonical)
        if (visibleMinutes > 0)     return L3;   // (0..59] → L3
        return L1;                                // degenerate → overview
    }

    /**
     * Smallest tick (in seconds) appropriate for the tier, per spec 1.1.1.
     */
    public int minTickSeconds() {
        switch (this) {
            case L1: return 3600;
            case L2: return 300;
            case L3: return 1;
            default: return 3600;
        }
    }
}
