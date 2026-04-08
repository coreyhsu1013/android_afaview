package remotedvr.swiftconnection.stream;

import android.util.Log;

/**
 * Spec 5.2 / 7.1: 連線品質偵測
 *
 * Pure judgement helper. Caller supplies per-window metrics (frame drop
 * ratio + round-trip latency) and we label the link as GOOD or UNSTABLE.
 * Thresholds:
 *
 * <ul>
 *   <li>frame drop &gt; 10% → UNSTABLE</li>
 *   <li>latency &gt; 2000 ms → UNSTABLE</li>
 *   <li>otherwise → GOOD</li>
 * </ul>
 *
 * Keeping this as a single static method means tests don't need any
 * Android runtime and the UI layer just maps the label to
 * {@code ConnectionStatus.UNSTABLE}/{@code ONLINE}.
 */
public final class LinkQualityEvaluator {

    public enum Quality { GOOD, UNSTABLE }

    public static final double DROP_THRESHOLD = 0.10;     // 10%
    public static final long LATENCY_THRESHOLD_MS = 2000; // 2s

    private static Quality sLastLogged = null;

    private LinkQualityEvaluator() {}

    /**
     * @param dropRatio fraction in [0.0, 1.0]; negative treated as 0
     * @param latencyMs round-trip in ms; negative treated as 0
     */
    public static Quality evaluate(double dropRatio, long latencyMs) {
        Quality q;
        if (dropRatio > DROP_THRESHOLD) q = Quality.UNSTABLE;
        else if (latencyMs > LATENCY_THRESHOLD_MS) q = Quality.UNSTABLE;
        else q = Quality.GOOD;
        if (q != sLastLogged) {
            Log.d("LinkQuality", "status=" + (q == Quality.GOOD ? "ONLINE" : "UNSTABLE")
                    + ", drop=" + dropRatio + ", latency=" + latencyMs + "ms");
            sLastLogged = q;
        }
        return q;
    }
}
