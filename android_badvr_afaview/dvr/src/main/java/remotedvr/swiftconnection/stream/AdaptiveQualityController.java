package remotedvr.swiftconnection.stream;

import android.util.Log;

/**
 * Spec 2.3.1: 自動畫質切換
 *
 * Pure state machine. Caller feeds observed bitrate samples (kbps) and the
 * controller decides whether the stream should switch between HQ (main) and
 * LQ (sub) based on a hysteresis rule:
 *
 * <ul>
 *   <li>HQ → LQ: 3 consecutive samples below {@link #LOW_KBPS} (500 kbps)</li>
 *   <li>LQ → HQ: 5 consecutive samples above {@link #HIGH_KBPS} (1500 kbps)</li>
 * </ul>
 *
 * The counters reset any time a sample falls on the "wrong side" of its
 * threshold, so we require sustained conditions before flipping. No timers,
 * no Android deps — unit-testable as a plain POJO.
 */
public final class AdaptiveQualityController {

    public enum Quality { HQ, LQ }

    public static final int LOW_KBPS = 500;
    public static final int HIGH_KBPS = 1500;
    public static final int DOWNGRADE_STREAK = 3;
    public static final int UPGRADE_STREAK = 5;

    private Quality current;
    private int lowStreak;
    private int highStreak;

    public AdaptiveQualityController(Quality initial) {
        this.current = initial;
    }

    public Quality current() {
        return current;
    }

    /**
     * Feed one bitrate sample. Returns the (possibly new) current quality.
     * Callers should compare to the previous value to decide whether to
     * issue an actual stream switch.
     */
    public Quality onSample(int kbps) {
        if (current == Quality.HQ) {
            if (kbps < LOW_KBPS) {
                lowStreak++;
                if (lowStreak >= DOWNGRADE_STREAK) {
                    current = Quality.LQ;
                    lowStreak = 0;
                    highStreak = 0;
                    Log.d("AutoQuality", "switch to LQ, rate=" + kbps + "kbps");
                }
            } else {
                lowStreak = 0;
            }
        } else { // LQ
            if (kbps > HIGH_KBPS) {
                highStreak++;
                if (highStreak >= UPGRADE_STREAK) {
                    current = Quality.HQ;
                    lowStreak = 0;
                    highStreak = 0;
                    Log.d("AutoQuality", "switch to HQ, rate=" + kbps + "kbps");
                }
            } else {
                highStreak = 0;
            }
        }
        return current;
    }

    /** Test/diagnostic accessors. */
    int lowStreak() { return lowStreak; }
    int highStreak() { return highStreak; }
}
