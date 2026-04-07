package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import remotedvr.swiftconnection.Native.PeerSDK.Peer.LogList.Type.LogType;
import remotedvr.swiftconnection.dvr.EventLogParser;

public class EventLogParserTest {

    private static EventLogParser.EventRecord rec(long t, int color) {
        return new EventLogParser.EventRecord(t, color, 0, -1);
    }

    @Test
    public void classify_motionAndSensor() {
        assertEquals(EventLogParser.COLOR_MOTION, EventLogParser.classify(LogType.LogType_Motion));
        assertEquals(EventLogParser.COLOR_MOTION, EventLogParser.classify(LogType.LogType_MotionStop));
        assertEquals(EventLogParser.COLOR_MOTION, EventLogParser.classify(LogType.LogType_LR));
        assertEquals(EventLogParser.COLOR_MOTION, EventLogParser.classify(LogType.LogType_FR));
        assertEquals(EventLogParser.COLOR_MOTION, EventLogParser.classify(LogType.LogType_PP));
        assertEquals(EventLogParser.COLOR_SENSOR, EventLogParser.classify(LogType.LogType_Sensor));
        assertEquals(EventLogParser.COLOR_SENSOR, EventLogParser.classify(LogType.LogType_SensorStop));
        assertEquals(EventLogParser.COLOR_NORMAL, EventLogParser.classify(LogType.LogType_PowerOn));
        assertEquals(EventLogParser.COLOR_NORMAL, EventLogParser.classify(LogType.LogType_Reboot));
    }

    @Test
    public void findNextPrev_basic() {
        List<EventLogParser.EventRecord> list = new ArrayList<>();
        list.add(rec(100, EventLogParser.COLOR_MOTION));
        list.add(rec(200, EventLogParser.COLOR_SENSOR));
        list.add(rec(300, EventLogParser.COLOR_MOTION));

        assertEquals(0, EventLogParser.findNext(list, 50));
        assertEquals(1, EventLogParser.findNext(list, 100));
        assertEquals(2, EventLogParser.findNext(list, 250));
        assertEquals(-1, EventLogParser.findNext(list, 300));
        assertEquals(-1, EventLogParser.findNext(list, 9999));

        assertEquals(-1, EventLogParser.findPrev(list, 100));
        assertEquals(0, EventLogParser.findPrev(list, 200));
        assertEquals(1, EventLogParser.findPrev(list, 300));
        assertEquals(2, EventLogParser.findPrev(list, 9999));
    }

    @Test
    public void findNextPrev_emptyOrNull() {
        assertEquals(-1, EventLogParser.findNext(null, 0));
        assertEquals(-1, EventLogParser.findPrev(null, 0));
        assertEquals(-1, EventLogParser.findNext(new ArrayList<>(), 0));
        assertEquals(-1, EventLogParser.findPrev(new ArrayList<>(), 0));
    }

    @Test
    public void forDay_filtersByLocalYmd() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.set(2026, java.util.Calendar.APRIL, 8, 10, 0, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        long apr8 = c.getTimeInMillis();
        c.set(2026, java.util.Calendar.APRIL, 9, 10, 0, 0);
        long apr9 = c.getTimeInMillis();

        List<EventLogParser.EventRecord> list = new ArrayList<>();
        list.add(rec(apr8, EventLogParser.COLOR_MOTION));
        list.add(rec(apr9, EventLogParser.COLOR_SENSOR));

        List<EventLogParser.EventRecord> day = EventLogParser.forDay(list, 2026, 4, 8);
        assertEquals(1, day.size());
        assertTrue(day.get(0).timeMs == apr8);
    }
}
