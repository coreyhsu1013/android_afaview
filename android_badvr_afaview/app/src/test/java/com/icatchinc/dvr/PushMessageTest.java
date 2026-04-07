package com.icatchinc.dvr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import remotedvr.swiftconnection.push.PushMessage;

public class PushMessageTest {

    private static Map<String, String> data(String... kv) {
        Map<String, String> m = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return m;
    }

    @Test
    public void parsesFullPayload() {
        PushMessage pm = new PushMessage(data(
                "channel", "3",
                "type", "1",
                "datetime", "1700000000",
                "title", "Motion detected",
                "uuid", "abc-123"));
        assertEquals(3, pm.channel);
        assertEquals(1700000000L, pm.datetime);
        assertEquals("Motion detected", pm.alert);
        assertEquals("abc-123", pm.uuid);
        assertNotNull(pm.type);
    }

    @Test
    public void emptyMap_leavesPrimitivesAtDefault() {
        PushMessage pm = new PushMessage(data());
        assertEquals(0, pm.channel);
        assertEquals(0L, pm.datetime);
        assertNull(pm.alert);
        assertNull(pm.uuid);
        assertNull(pm.type);
    }

    @Test
    public void onlyTitle_otherFieldsRemainDefault() {
        PushMessage pm = new PushMessage(data("title", "hello"));
        assertEquals("hello", pm.alert);
        assertEquals(0, pm.channel);
    }

    @Test
    public void onlyUuid_keepsUuidOnly() {
        PushMessage pm = new PushMessage(data("uuid", "id-9"));
        assertEquals("id-9", pm.uuid);
        assertNull(pm.alert);
    }

    @Test
    public void datetimeAcceptsLongRange() {
        PushMessage pm = new PushMessage(data("datetime", "9999999999"));
        assertEquals(9999999999L, pm.datetime);
    }

    @Test
    public void channelZeroIsLegal() {
        PushMessage pm = new PushMessage(data("channel", "0"));
        assertEquals(0, pm.channel);
    }

    @Test
    public void toString_includesAllFields() {
        PushMessage pm = new PushMessage(data(
                "channel", "5",
                "datetime", "12345",
                "title", "alarm"));
        String s = pm.toString();
        org.junit.Assert.assertTrue(s.contains("alarm"));
        org.junit.Assert.assertTrue(s.contains("12345"));
        org.junit.Assert.assertTrue(s.contains("5"));
    }
}
