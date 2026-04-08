package remotedvr.swiftconnection.connection;

/**
 * Spec 7.2: 斷線自動重連
 *
 * Pure policy object. Caller asks {@link #nextDelayMs()} to get the delay
 * before the next retry; when retries are exhausted it returns -1 and the
 * caller should give up (surface 連線失敗 to the user). After a successful
 * reconnect, call {@link #reset()} so the next failure starts fresh.
 *
 * Default schedule: 2s, 4s, 8s, then give up (max 3 attempts).
 */
public final class ReconnectBackoff {

    public static final long[] DEFAULT_DELAYS_MS = { 2000L, 4000L, 8000L };

    private final long[] delays;
    private int attempt;

    public ReconnectBackoff() {
        this(DEFAULT_DELAYS_MS);
    }

    public ReconnectBackoff(long[] delaysMs) {
        this.delays = delaysMs;
        this.attempt = 0;
    }

    /**
     * @return the delay to wait before the next retry, or -1 if the retry
     *         budget is exhausted. Advances the internal attempt counter.
     */
    public long nextDelayMs() {
        if (attempt >= delays.length) return -1L;
        return delays[attempt++];
    }

    /** @return true iff {@link #nextDelayMs()} would still hand out a delay. */
    public boolean hasMore() {
        return attempt < delays.length;
    }

    /** @return 0-based index of the next attempt (0 = not started). */
    public int attempt() {
        return attempt;
    }

    /** Reset after a successful reconnect. */
    public void reset() {
        attempt = 0;
    }
}
