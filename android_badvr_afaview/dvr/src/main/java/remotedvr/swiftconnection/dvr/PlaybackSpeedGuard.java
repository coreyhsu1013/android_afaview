package remotedvr.swiftconnection.dvr;

/**
 * Bug fix helper: guards against NPE when a PEERSTREAM_SET_SPEED message
 * arrives with a null {@code msg.obj}. This was reproducible by tapping
 * the playback speed button 5 times in quick succession, where a racing
 * teardown / re-post could land a null payload. Unboxing the null to a
 * primitive double crashed the process at RemoteDVRActivity:2677.
 *
 * Kept as a tiny pure function so we can unit test the null / non-Double
 * / valid-Double branches without pulling in any Android deps.
 */
public final class PlaybackSpeedGuard {

    public static final double DEFAULT_SPEED = 1.0;

    private PlaybackSpeedGuard() {}

    /**
     * Resolve a handler message payload into a concrete play speed.
     *
     * @param obj       the raw {@code msg.obj}; may be null or a non-Double
     * @param lastKnown the caller's last known good speed; used when obj
     *                  is null so we keep playback on whatever rate the
     *                  user had just set instead of snapping to 1.0
     * @return a finite, non-null speed value safe to pass to
     *         {@code PeerStream.setSpeed(double)}
     */
    public static double resolve(Object obj, double lastKnown) {
        if (obj instanceof Double) {
            double v = (Double) obj;
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                return sanitizeLastKnown(lastKnown);
            }
            return v;
        }
        if (obj instanceof Number) {
            double v = ((Number) obj).doubleValue();
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                return sanitizeLastKnown(lastKnown);
            }
            return v;
        }
        return sanitizeLastKnown(lastKnown);
    }

    private static double sanitizeLastKnown(double lastKnown) {
        if (Double.isNaN(lastKnown) || Double.isInfinite(lastKnown)
                || lastKnown == 0.0) {
            return DEFAULT_SPEED;
        }
        return lastKnown;
    }
}
