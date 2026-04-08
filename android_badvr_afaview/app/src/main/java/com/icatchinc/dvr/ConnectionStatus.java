package com.icatchinc.dvr;

/**
 * Spec 7.1: 連線狀態指示
 *
 * Four-state traffic light shown on MainActivity's connected_status_iv:
 *
 * <ul>
 *   <li>{@link #OFFLINE} — red, no connection</li>
 *   <li>{@link #CONNECTING} — solid yellow, session handshaking</li>
 *   <li>{@link #UNSTABLE} — amber ring, connected but link quality poor
 *       (frame drop &gt; 10% or latency &gt; 2s — see spec 5.2)</li>
 *   <li>{@link #ONLINE} — green, healthy</li>
 * </ul>
 *
 * Kept as a pure enum with a drawable-id getter so MainActivity can route
 * state → image in one place. Actual quality evaluation (spec 5.2) will
 * feed this via a follow-up LinkQualityEvaluator.
 */
public enum ConnectionStatus {
    OFFLINE   (R.drawable.btn_offline),
    CONNECTING(R.drawable.btn_connecting),
    UNSTABLE  (R.drawable.btn_unstable),
    ONLINE    (R.drawable.btn_online);

    private final int drawableRes;

    ConnectionStatus(int drawableRes) {
        this.drawableRes = drawableRes;
    }

    public int drawableRes() {
        return drawableRes;
    }
}
