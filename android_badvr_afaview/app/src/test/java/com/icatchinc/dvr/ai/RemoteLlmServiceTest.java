package com.icatchinc.dvr.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Tests for RemoteLlmService.parseResponse — the JSON → AiCommand mapping that
 * runs on LLM output. Does not exercise the network call.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RemoteLlmServiceTest {

    private RemoteLlmService svc;

    @Before
    public void setUp() {
        svc = new RemoteLlmService("https://example.com/v1", "fake-key");
    }

    @Test
    public void parse_live() throws Exception {
        AiCommand cmd = svc.parseResponse("{\"action\":\"live\"}", "回到即時");
        assertEquals(AiCommand.Action.LIVE, cmd.action);
        assertEquals("回到即時", cmd.rawText);
        assertTrue(cmd.isValid());
    }

    @Test
    public void parse_snapshot() throws Exception {
        AiCommand cmd = svc.parseResponse("{\"action\":\"snapshot\"}", "截圖");
        assertEquals(AiCommand.Action.SNAPSHOT, cmd.action);
    }

    @Test
    public void parse_download() throws Exception {
        AiCommand cmd = svc.parseResponse("{\"action\":\"download\"}", "下載");
        assertEquals(AiCommand.Action.DOWNLOAD, cmd.action);
    }

    @Test
    public void parse_relayActivate() throws Exception {
        AiCommand cmd = svc.parseResponse("{\"action\":\"relay_activate\"}", "開門");
        assertEquals(AiCommand.Action.RELAY_ACTIVATE, cmd.action);
    }

    @Test
    public void parse_switchCamera_withChannel() throws Exception {
        AiCommand cmd = svc.parseResponse(
                "{\"action\":\"switch_camera\",\"camera\":3}", "切到三號");
        assertEquals(AiCommand.Action.SWITCH_CAMERA, cmd.action);
        assertEquals(3, cmd.camera);
    }

    @Test
    public void parse_playback_withDatetime() throws Exception {
        AiCommand cmd = svc.parseResponse(
                "{\"action\":\"playback\",\"datetime\":\"2026-03-28T15:00:00\",\"camera\":-1}",
                "播放昨天下午3點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertEquals(-1, cmd.camera);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        long expected = sdf.parse("2026-03-28T15:00:00").getTime();
        assertEquals(expected, cmd.datetime);
    }

    @Test
    public void parse_playback_emptyDatetime_leavesZero() throws Exception {
        AiCommand cmd = svc.parseResponse(
                "{\"action\":\"playback\",\"datetime\":\"\"}", "播放");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertEquals(0L, cmd.datetime);
    }

    @Test
    public void parse_playback_invalidDatetime_silentFallback() throws Exception {
        AiCommand cmd = svc.parseResponse(
                "{\"action\":\"playback\",\"datetime\":\"not-a-date\"}", "播放");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertEquals(0L, cmd.datetime);
    }

    @Test
    public void parse_unknown_withError() throws Exception {
        AiCommand cmd = svc.parseResponse(
                "{\"action\":\"unknown\",\"error\":\"看不懂\"}", "ㄚㄚㄚ");
        assertEquals(AiCommand.Action.UNKNOWN, cmd.action);
        assertEquals("看不懂", cmd.errorMessage);
    }

    @Test
    public void parse_unknown_noErrorField_usesDefault() throws Exception {
        AiCommand cmd = svc.parseResponse("{\"action\":\"unknown\"}", "?");
        assertEquals(AiCommand.Action.UNKNOWN, cmd.action);
        assertEquals("無法理解指令", cmd.errorMessage);
    }

    @Test
    public void parse_unrecognizedAction_fallsToUnknown() throws Exception {
        AiCommand cmd = svc.parseResponse("{\"action\":\"dance\"}", "dance");
        assertEquals(AiCommand.Action.UNKNOWN, cmd.action);
    }

    @Test
    public void parse_missingAction_fallsToUnknown() throws Exception {
        AiCommand cmd = svc.parseResponse("{}", "");
        assertEquals(AiCommand.Action.UNKNOWN, cmd.action);
    }

    @Test
    public void parse_cameraDefault_minusOne() throws Exception {
        AiCommand cmd = svc.parseResponse("{\"action\":\"live\"}", "");
        assertEquals(-1, cmd.camera);
    }

    @Test
    public void parse_durationField() throws Exception {
        AiCommand cmd = svc.parseResponse(
                "{\"action\":\"download\",\"duration\":60}", "下載一分鐘");
        assertEquals(60, cmd.durationSec);
    }

    @Test
    public void parse_rawText_preserved() throws Exception {
        String userInput = "隨便一句話";
        AiCommand cmd = svc.parseResponse("{\"action\":\"live\"}", userInput);
        assertEquals(userInput, cmd.rawText);
    }

    @Test(expected = Exception.class)
    public void parse_invalidJson_throws() throws Exception {
        svc.parseResponse("not json at all", "");
    }
}
