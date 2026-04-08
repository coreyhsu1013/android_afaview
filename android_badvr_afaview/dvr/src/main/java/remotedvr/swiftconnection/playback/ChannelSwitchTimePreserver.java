package remotedvr.swiftconnection.playback;

/**
 * Spec 1.3.2: 回放中切鏡頭必須保持在同一時間點，不重置為段頭。
 *
 * Pure decision helper. Given the previous and new (videoMask, audioMask)
 * pair passed through {@code PeerStream.setChannelMask}, decides whether
 * the caller should re-seek the playback stream back to the previously
 * captured time so the user perceives a seamless channel switch.
 *
 * Rules:
 * <ul>
 *   <li>If the video channel set changed (bits differ), return {@code true}.
 *       This is the "切鏡頭" case spec 1.3.2 targets.</li>
 *   <li>If only the audio mask changed (mute/unmute), return {@code false}.
 *       Audio toggles don't tear the video stream; a re-seek would cause an
 *       unnecessary loading flash.</li>
 *   <li>If nothing changed, return {@code false}.</li>
 *   <li>If either "previous" mask is negative (sentinel "not captured"),
 *       return {@code false} — nothing to restore from.</li>
 * </ul>
 */
public final class ChannelSwitchTimePreserver {

    private ChannelSwitchTimePreserver() { }

    public static boolean shouldRestoreTime(
            int prevVideoMask, int prevAudioMask,
            int newVideoMask, int newAudioMask) {
        if (prevVideoMask < 0 || prevAudioMask < 0) return false;
        if (newVideoMask == 0) return false;   // muting video, not a switch
        return prevVideoMask != newVideoMask;
    }
}
