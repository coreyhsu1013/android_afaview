package com.icatchinc.dvr.playback;

/**
 * Spec 6.2: 剪輯下載時間限制
 *
 * Hard cap at 30 minutes per clip. The picker UI already offers only
 * values in {30s..30m}, but we run this check right before firing the
 * backup Message so any future code path that builds a custom range
 * can't exceed the limit — which would otherwise blow up the user's
 * storage and spam the DVR with a multi-hour backup job.
 */
public final class ClipDurationValidator {

    public static final int MAX_CLIP_SECONDS = 30 * 60; // 30 min
    public static final int MIN_CLIP_SECONDS = 1;

    private ClipDurationValidator() {}

    /** @return true iff {@code seconds} is in [1, 1800]. */
    public static boolean isValid(int seconds) {
        return seconds >= MIN_CLIP_SECONDS && seconds <= MAX_CLIP_SECONDS;
    }

    /** Clamp to [1, 1800]. Non-positive input returns {@link #MIN_CLIP_SECONDS}. */
    public static int clamp(int seconds) {
        if (seconds < MIN_CLIP_SECONDS) return MIN_CLIP_SECONDS;
        if (seconds > MAX_CLIP_SECONDS) return MAX_CLIP_SECONDS;
        return seconds;
    }
}
