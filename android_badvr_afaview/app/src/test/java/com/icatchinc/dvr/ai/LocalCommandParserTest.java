package com.icatchinc.dvr.ai;

import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for LocalCommandParser (陽春 LLM).
 * Tests all Chinese NLP parsing: playback, camera, relay, live, snapshot, download.
 */
public class LocalCommandParserTest {

    private LocalCommandParser parser;

    @Before
    public void setUp() {
        parser = new LocalCommandParser();
    }

    // ============================================================
    // Helper: synchronous parse
    // ============================================================

    private AiCommand parse(String text) {
        final AtomicReference<AiCommand> ref = new AtomicReference<>();
        final AtomicReference<String> errorRef = new AtomicReference<>();
        final CountDownLatch latch = new CountDownLatch(1);

        parser.parseCommand(text, new AiCommandService.CommandCallback() {
            @Override
            public void onResult(AiCommand command) {
                ref.set(command);
                latch.countDown();
            }

            @Override
            public void onError(String errorMessage) {
                errorRef.set(errorMessage);
                latch.countDown();
            }
        });

        try {
            assertTrue("Callback should complete within 1s", latch.await(1, TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            fail("Interrupted");
        }

        if (errorRef.get() != null) {
            AiCommand errCmd = new AiCommand();
            errCmd.errorMessage = errorRef.get();
            return errCmd;
        }
        return ref.get();
    }

    // ============================================================
    // Null / Empty input
    // ============================================================

    @Test
    public void testNullInput() {
        AiCommand cmd = parse(null);
        assertNotNull(cmd.errorMessage);
        assertFalse(cmd.errorMessage.isEmpty());
    }

    @Test
    public void testEmptyInput() {
        AiCommand cmd = parse("");
        assertNotNull(cmd.errorMessage);
    }

    @Test
    public void testWhitespaceInput() {
        AiCommand cmd = parse("   ");
        assertNotNull(cmd.errorMessage);
    }

    // ============================================================
    // Playback - relative day
    // ============================================================

    @Test
    public void testPlaybackYesterday3pm() {
        AiCommand cmd = parse("播放昨天下午3點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertTrue(cmd.isValid());
        assertTrue(cmd.datetime > 0);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));

        // Should be yesterday
        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.DAY_OF_MONTH, -1);
        assertEquals(expected.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testPlaybackDayBeforeYesterday() {
        AiCommand cmd = parse("回放前天早上9點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY));

        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.DAY_OF_MONTH, -2);
        assertEquals(expected.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testPlaybackThreeDaysBefore() {
        AiCommand cmd = parse("看大前天晚上8點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(20, cal.get(Calendar.HOUR_OF_DAY));

        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.DAY_OF_MONTH, -3);
        assertEquals(expected.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testPlaybackToday() {
        AiCommand cmd = parse("播放今天中午");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(12, cal.get(Calendar.HOUR_OF_DAY));

        Calendar today = Calendar.getInstance();
        assertEquals(today.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }

    // ============================================================
    // Playback - N days ago
    // ============================================================

    @Test
    public void testPlaybackNDaysAgo() {
        AiCommand cmd = parse("查5天前下午2點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(14, cal.get(Calendar.HOUR_OF_DAY));

        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.DAY_OF_MONTH, -5);
        assertEquals(expected.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }

    // ============================================================
    // Playback - specific hours
    // ============================================================

    @Test
    public void testPlaybackSpecificHour() {
        AiCommand cmd = parse("播放昨天15點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackHalfHour() {
        AiCommand cmd = parse("播放昨天3點半");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(30, cal.get(Calendar.MINUTE));
    }

    @Test
    public void testPlaybackMinutes() {
        AiCommand cmd = parse("播放昨天下午3點45分");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
    }

    // ============================================================
    // Playback - time periods without specific hour
    // ============================================================

    @Test
    public void testPlaybackMorning() {
        AiCommand cmd = parse("看昨天早上");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackAfternoon() {
        AiCommand cmd = parse("看今天下午");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(14, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackEvening() {
        AiCommand cmd = parse("播放昨天晚上");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(20, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackNight() {
        AiCommand cmd = parse("看昨天凌晨");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(2, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackDusk() {
        AiCommand cmd = parse("看今天傍晚");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(17, cal.get(Calendar.HOUR_OF_DAY));
    }

    // ============================================================
    // Playback - hours/minutes ago
    // ============================================================

    @Test
    public void testPlaybackHoursAgo() {
        long beforeMs = System.currentTimeMillis();
        AiCommand cmd = parse("看2小時前");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.HOUR_OF_DAY, -2);

        // Allow 2 seconds tolerance
        long diff = Math.abs(cmd.datetime - expected.getTimeInMillis());
        assertTrue("Should be ~2 hours ago, diff=" + diff, diff < 2000);
    }

    @Test
    public void testPlaybackMinutesAgo() {
        AiCommand cmd = parse("查30分鐘前");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.MINUTE, -30);

        long diff = Math.abs(cmd.datetime - expected.getTimeInMillis());
        assertTrue("Should be ~30 minutes ago", diff < 2000);
    }

    @Test
    public void testPlaybackMinutesAgoShort() {
        AiCommand cmd = parse("看10分前");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.MINUTE, -10);

        long diff = Math.abs(cmd.datetime - expected.getTimeInMillis());
        assertTrue("Should be ~10 minutes ago", diff < 2000);
    }

    // ============================================================
    // Playback - day of week
    // ============================================================

    @Test
    public void testPlaybackLastMonday() {
        AiCommand cmd = parse("回放上禮拜一下午3點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(Calendar.MONDAY, cal.get(Calendar.DAY_OF_WEEK));
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackLastFriday() {
        AiCommand cmd = parse("看上週五晚上");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(Calendar.FRIDAY, cal.get(Calendar.DAY_OF_WEEK));
    }

    @Test
    public void testPlaybackLastSunday() {
        AiCommand cmd = parse("播放上禮拜日");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(Calendar.SUNDAY, cal.get(Calendar.DAY_OF_WEEK));
    }

    // ============================================================
    // Playback - with camera number
    // ============================================================

    @Test
    public void testPlaybackWithCamera() {
        AiCommand cmd = parse("播放昨天下午3點第2台攝影機");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertEquals(2, cmd.camera);
    }

    // ============================================================
    // Switch camera
    // ============================================================

    @Test
    public void testSwitchCamera() {
        AiCommand cmd = parse("切到第2台攝影機");
        assertEquals(AiCommand.Action.SWITCH_CAMERA, cmd.action);
        assertEquals(2, cmd.camera);
    }

    @Test
    public void testSwitchCameraShort() {
        AiCommand cmd = parse("切換第3台攝影機");
        assertEquals(AiCommand.Action.SWITCH_CAMERA, cmd.action);
        assertEquals(3, cmd.camera);
    }

    @Test
    public void testSwitchCameraVariant() {
        AiCommand cmd = parse("第1號攝影機");
        assertEquals(AiCommand.Action.SWITCH_CAMERA, cmd.action);
        assertEquals(1, cmd.camera);
    }

    @Test
    public void testSwitchCameraNumberOnly() {
        AiCommand cmd = parse("切到4台");
        assertEquals(AiCommand.Action.SWITCH_CAMERA, cmd.action);
        assertEquals(4, cmd.camera);
    }

    // ============================================================
    // Relay / Gate
    // ============================================================

    @Test
    public void testRelayOpenDoor() {
        AiCommand cmd = parse("開門");
        assertEquals(AiCommand.Action.RELAY_ACTIVATE, cmd.action);
        assertTrue(cmd.isValid());
    }

    @Test
    public void testRelayOpenGate() {
        AiCommand cmd = parse("開閘門");
        assertEquals(AiCommand.Action.RELAY_ACTIVATE, cmd.action);
    }

    @Test
    public void testRelayRollingDoor() {
        AiCommand cmd = parse("開鐵捲門");
        assertEquals(AiCommand.Action.RELAY_ACTIVATE, cmd.action);
    }

    @Test
    public void testRelayMainDoor() {
        AiCommand cmd = parse("開大門");
        assertEquals(AiCommand.Action.RELAY_ACTIVATE, cmd.action);
    }

    @Test
    public void testRelayActivateDoor() {
        AiCommand cmd = parse("啟動門");
        assertEquals(AiCommand.Action.RELAY_ACTIVATE, cmd.action);
    }

    // ============================================================
    // Live
    // ============================================================

    @Test
    public void testLiveRealtime() {
        AiCommand cmd = parse("即時影像");
        assertEquals(AiCommand.Action.LIVE, cmd.action);
        assertTrue(cmd.isValid());
    }

    @Test
    public void testLiveBroadcast() {
        AiCommand cmd = parse("直播畫面");
        assertEquals(AiCommand.Action.LIVE, cmd.action);
    }

    @Test
    public void testLiveScene() {
        AiCommand cmd = parse("看現場");
        assertEquals(AiCommand.Action.LIVE, cmd.action);
    }

    @Test
    public void testLiveEnglish() {
        AiCommand cmd = parse("切到LIVE");
        assertEquals(AiCommand.Action.LIVE, cmd.action);
    }

    @Test
    public void testLiveEnglishLower() {
        AiCommand cmd = parse("live");
        assertEquals(AiCommand.Action.LIVE, cmd.action);
    }

    // ============================================================
    // Snapshot
    // ============================================================

    @Test
    public void testSnapshot() {
        AiCommand cmd = parse("截圖");
        assertEquals(AiCommand.Action.SNAPSHOT, cmd.action);
        assertTrue(cmd.isValid());
    }

    @Test
    public void testSnapshotPhoto() {
        AiCommand cmd = parse("拍照");
        assertEquals(AiCommand.Action.SNAPSHOT, cmd.action);
    }

    @Test
    public void testSnapshotCapture() {
        AiCommand cmd = parse("擷取畫面");
        assertEquals(AiCommand.Action.SNAPSHOT, cmd.action);
    }

    @Test
    public void testSnapshotSave() {
        AiCommand cmd = parse("存圖");
        assertEquals(AiCommand.Action.SNAPSHOT, cmd.action);
    }

    @Test
    public void testSnapshotScreen() {
        AiCommand cmd = parse("螢幕截圖");
        assertEquals(AiCommand.Action.SNAPSHOT, cmd.action);
    }

    // ============================================================
    // Download
    // ============================================================

    @Test
    public void testDownload() {
        AiCommand cmd = parse("下載");
        assertEquals(AiCommand.Action.DOWNLOAD, cmd.action);
        assertTrue(cmd.isValid());
    }

    @Test
    public void testDownloadBackup() {
        AiCommand cmd = parse("備份影片");
        assertEquals(AiCommand.Action.DOWNLOAD, cmd.action);
    }

    @Test
    public void testDownloadSave() {
        AiCommand cmd = parse("存檔");
        assertEquals(AiCommand.Action.DOWNLOAD, cmd.action);
    }

    @Test
    public void testDownloadExport() {
        AiCommand cmd = parse("匯出影片");
        assertEquals(AiCommand.Action.DOWNLOAD, cmd.action);
    }

    // ============================================================
    // Unknown / unrecognized
    // ============================================================

    @Test
    public void testUnknownCommand() {
        AiCommand cmd = parse("你好嗎");
        assertEquals(AiCommand.Action.UNKNOWN, cmd.action);
        assertFalse(cmd.isValid());
        assertNotNull(cmd.errorMessage);
        assertTrue(cmd.errorMessage.contains("無法理解"));
    }

    @Test
    public void testRandomText() {
        AiCommand cmd = parse("天氣如何");
        assertEquals(AiCommand.Action.UNKNOWN, cmd.action);
        assertFalse(cmd.isValid());
    }

    // ============================================================
    // AiCommand model tests
    // ============================================================

    @Test
    public void testAiCommandDefaults() {
        AiCommand cmd = new AiCommand();
        assertEquals(AiCommand.Action.UNKNOWN, cmd.action);
        assertEquals(0, cmd.datetime);
        assertEquals(-1, cmd.camera);
        assertEquals(0, cmd.durationSec);
        assertEquals("", cmd.rawText);
        assertEquals("", cmd.errorMessage);
        assertFalse(cmd.isValid());
    }

    @Test
    public void testAiCommandValidPlayback() {
        AiCommand cmd = new AiCommand();
        cmd.action = AiCommand.Action.PLAYBACK;
        cmd.datetime = System.currentTimeMillis();
        assertTrue(cmd.isValid());
    }

    @Test
    public void testAiCommandRawTextPreserved() {
        AiCommand cmd = parse("截圖");
        assertEquals("截圖", cmd.rawText);
    }

    // ============================================================
    // Edge cases
    // ============================================================

    @Test
    public void testPlaybackAmPmAmbiguity_afternoon3() {
        // "下午3點" should resolve to 15:00
        AiCommand cmd = parse("播放今天下午3點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackAmPmAmbiguity_morning3() {
        // "早上3點" should resolve to 03:00
        AiCommand cmd = parse("播放今天早上3點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(3, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackNoon() {
        AiCommand cmd = parse("看今天中午");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(12, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackEvening8pm() {
        AiCommand cmd = parse("播放昨天晚上8點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(20, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlayback24HourFormat() {
        AiCommand cmd = parse("播放昨天20點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(20, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackWithAlternateKeyword_find() {
        AiCommand cmd = parse("找昨天下午的錄影");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
    }

    @Test
    public void testPlaybackWithAlternateKeyword_check() {
        AiCommand cmd = parse("調昨天早上");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
    }

    @Test
    public void testMultipleCamerasIgnored() {
        // Only first camera mentioned should be captured
        AiCommand cmd = parse("切到第2台攝影機");
        assertEquals(AiCommand.Action.SWITCH_CAMERA, cmd.action);
        assertEquals(2, cmd.camera);
    }

    // ============================================================
    // Bug regression: "X小時前" should NOT override specific date+time
    // ============================================================

    @Test
    public void testPlaybackYesterdayTakesPriorityOverHoursAgo() {
        // "昨天下午3點" has both "昨天"+"3點" AND could match "X小時前"
        // if user accidentally mixes patterns. Specific date should win.
        AiCommand cmd = parse("播放昨天下午3點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));

        // Should be yesterday, not relative to now
        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.DAY_OF_MONTH, -1);
        assertEquals(expected.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testHoursAgoStandalone() {
        // "3小時前" alone (no specific date) should work relative to now
        AiCommand cmd = parse("看3個小時前");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.HOUR_OF_DAY, -3);
        long diff = Math.abs(cmd.datetime - expected.getTimeInMillis());
        assertTrue("Should be ~3 hours ago, diff=" + diff, diff < 2000);
    }

    @Test
    public void testMinutesAgoStandalone() {
        // "15分鐘前" alone should work
        AiCommand cmd = parse("查15分鐘前");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);

        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.MINUTE, -15);
        long diff = Math.abs(cmd.datetime - expected.getTimeInMillis());
        assertTrue("Should be ~15 minutes ago", diff < 2000);
    }

    // ============================================================
    // Bug regression: AM/PM boundary cases
    // ============================================================

    @Test
    public void testPlaybackNoon12() {
        // "中午12點" should be 12:00, not 0:00 or 24:00
        AiCommand cmd = parse("播放今天中午12點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(12, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackAfternoon12_staysAt12() {
        // "下午12點" — ambiguous, but should stay 12 (not become 24)
        AiCommand cmd = parse("播放今天下午12點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(12, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackEvening6() {
        // "晚上6點" should become 18
        AiCommand cmd = parse("播放今天晚上6點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(18, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackMorning6() {
        // "早上6點" should stay at 6
        AiCommand cmd = parse("播放今天早上6點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(6, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackDawn3() {
        // "凌晨3點" should stay at 3
        AiCommand cmd = parse("播放今天凌晨3點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(3, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testPlaybackMidnight12() {
        // "凌晨12點" — edge case, should stay 12 (user probably means noon but said 凌晨)
        // Parser won't adjust since 凌晨 is in exclusion list
        AiCommand cmd = parse("播放今天凌晨12點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(12, cal.get(Calendar.HOUR_OF_DAY));
    }

    // ============================================================
    // searchEvent semantic flag (Phase 4)
    // ============================================================

    @Test
    public void searchEvent_personArrived() {
        AiCommand cmd = parse("看昨天有人來");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertTrue("searchEvent should be true for 有人來", cmd.searchEvent);
    }

    @Test
    public void searchEvent_motion() {
        AiCommand cmd = parse("看昨天下午有動作");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertTrue(cmd.searchEvent);
    }

    @Test
    public void searchEvent_alarm() {
        AiCommand cmd = parse("查昨天晚上的警報");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertTrue(cmd.searchEvent);
    }

    @Test
    public void searchEvent_falseWhenPlainPlayback() {
        AiCommand cmd = parse("播放昨天下午3點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertFalse("searchEvent should default false", cmd.searchEvent);
    }

    @Test
    public void searchEvent_withCameraNumber() {
        // semantic search + camera filter combined
        AiCommand cmd = parse("看昨天第3台攝影機有沒有人");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertTrue(cmd.searchEvent);
        assertEquals(3, cmd.camera);
    }

    // ============================================================
    // 24-hour values that are already PM — no double-adjust
    // ============================================================

    @Test
    public void hour23_withEveningKeyword_staysAt23_notOverflow() {
        // "晚上23點" — 23 is already PM, must NOT add 12
        AiCommand cmd = parse("播放今天晚上23點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void hour15_withAfternoon_staysAt15() {
        // "下午15點" — 15 already PM, no double adjust
        AiCommand cmd = parse("播放昨天下午15點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
    }

    // ============================================================
    // Playback intent with no time → falls through to unknown
    // ============================================================

    @Test
    public void playbackKeywordWithoutTime_fallsThrough() {
        // "播放" alone has the playback keyword but no time anchor.
        // Parser should not return PLAYBACK without a datetime —
        // it falls through to UNKNOWN (or to whichever later parser matches).
        AiCommand cmd = parse("播放");
        assertNotEquals("playback without time must not produce PLAYBACK action",
                AiCommand.Action.PLAYBACK, cmd.action);
    }

    // ============================================================
    // Bug regression: dayAgo digits should not eat hour digits
    // ============================================================

    @Test
    public void daysAgoRegex_doesNotConfuseWithHourMarker() {
        // "5天前下午3點" — "5天前" must match days, "3點" must match hour separately
        AiCommand cmd = parse("看5天前下午3點");
        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(cmd.datetime);
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
        Calendar expected = Calendar.getInstance();
        expected.add(Calendar.DAY_OF_MONTH, -5);
        assertEquals(expected.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }
}
