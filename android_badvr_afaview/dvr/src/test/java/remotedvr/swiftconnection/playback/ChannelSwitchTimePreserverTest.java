package remotedvr.swiftconnection.playback;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ChannelSwitchTimePreserverTest {

    @Test
    public void videoChannelChanged_restore() {
        assertTrue(ChannelSwitchTimePreserver.shouldRestoreTime(
                0x01, 0x01, 0x02, 0x01));
    }

    @Test
    public void videoChannelAddedMultiView_restore() {
        assertTrue(ChannelSwitchTimePreserver.shouldRestoreTime(
                0x01, 0x00, 0x0F, 0x00));
    }

    @Test
    public void onlyAudioChanged_noRestore() {
        assertFalse(ChannelSwitchTimePreserver.shouldRestoreTime(
                0x01, 0x00, 0x01, 0x01));
    }

    @Test
    public void unmuteAudio_noRestore() {
        assertFalse(ChannelSwitchTimePreserver.shouldRestoreTime(
                0x01, 0x01, 0x01, 0x00));
    }

    @Test
    public void identicalMasks_noRestore() {
        assertFalse(ChannelSwitchTimePreserver.shouldRestoreTime(
                0x0F, 0x01, 0x0F, 0x01));
    }

    @Test
    public void newVideoZero_noRestore_isPauseOrMute() {
        assertFalse(ChannelSwitchTimePreserver.shouldRestoreTime(
                0x01, 0x01, 0x00, 0x00));
    }

    @Test
    public void prevVideoNegativeSentinel_noRestore() {
        assertFalse(ChannelSwitchTimePreserver.shouldRestoreTime(
                -1, -1, 0x02, 0x00));
    }

    @Test
    public void prevAudioNegativeSentinel_noRestore() {
        assertFalse(ChannelSwitchTimePreserver.shouldRestoreTime(
                0x01, -1, 0x02, 0x00));
    }
}
