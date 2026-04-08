package remotedvr.swiftconnection.connection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReconnectBackoffTest {

    @Test
    public void defaultSchedule_is_2_4_8() {
        ReconnectBackoff b = new ReconnectBackoff();
        assertEquals(2000L, b.nextDelayMs());
        assertEquals(4000L, b.nextDelayMs());
        assertEquals(8000L, b.nextDelayMs());
    }

    @Test
    public void exhausted_returnsMinusOne() {
        ReconnectBackoff b = new ReconnectBackoff();
        b.nextDelayMs();
        b.nextDelayMs();
        b.nextDelayMs();
        assertEquals(-1L, b.nextDelayMs());
        assertEquals(-1L, b.nextDelayMs());
    }

    @Test
    public void hasMore_tracksExhaustion() {
        ReconnectBackoff b = new ReconnectBackoff();
        assertTrue(b.hasMore());
        b.nextDelayMs();
        b.nextDelayMs();
        assertTrue(b.hasMore());
        b.nextDelayMs();
        assertFalse(b.hasMore());
    }

    @Test
    public void reset_startsOver() {
        ReconnectBackoff b = new ReconnectBackoff();
        b.nextDelayMs();
        b.nextDelayMs();
        b.reset();
        assertEquals(0, b.attempt());
        assertEquals(2000L, b.nextDelayMs());
    }

    @Test
    public void customSchedule() {
        ReconnectBackoff b = new ReconnectBackoff(new long[]{100L, 200L});
        assertEquals(100L, b.nextDelayMs());
        assertEquals(200L, b.nextDelayMs());
        assertEquals(-1L, b.nextDelayMs());
    }
}
