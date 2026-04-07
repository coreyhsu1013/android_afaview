package com.icatchinc.dvr.ai;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for AiCommand model.
 */
public class AiCommandTest {

    @Test
    public void testDefaultsAreUnknown() {
        AiCommand cmd = new AiCommand();
        assertEquals(AiCommand.Action.UNKNOWN, cmd.action);
        assertFalse(cmd.isValid());
    }

    @Test
    public void testAllActionsAreValid() {
        for (AiCommand.Action action : AiCommand.Action.values()) {
            AiCommand cmd = new AiCommand();
            cmd.action = action;
            if (action == AiCommand.Action.UNKNOWN) {
                assertFalse(cmd.isValid());
            } else {
                assertTrue(action.name() + " should be valid", cmd.isValid());
            }
        }
    }

    @Test
    public void testActionEnumValues() {
        // Ensure all expected actions exist
        AiCommand.Action[] actions = AiCommand.Action.values();
        assertEquals(7, actions.length);
        assertNotNull(AiCommand.Action.PLAYBACK);
        assertNotNull(AiCommand.Action.LIVE);
        assertNotNull(AiCommand.Action.SWITCH_CAMERA);
        assertNotNull(AiCommand.Action.DOWNLOAD);
        assertNotNull(AiCommand.Action.RELAY_ACTIVATE);
        assertNotNull(AiCommand.Action.SNAPSHOT);
        assertNotNull(AiCommand.Action.UNKNOWN);
    }

    @Test
    public void testFieldAssignment() {
        AiCommand cmd = new AiCommand();
        cmd.action = AiCommand.Action.PLAYBACK;
        cmd.datetime = 1234567890000L;
        cmd.camera = 2;
        cmd.durationSec = 60;
        cmd.rawText = "test input";
        cmd.errorMessage = "";

        assertEquals(AiCommand.Action.PLAYBACK, cmd.action);
        assertEquals(1234567890000L, cmd.datetime);
        assertEquals(2, cmd.camera);
        assertEquals(60, cmd.durationSec);
        assertEquals("test input", cmd.rawText);
        assertTrue(cmd.isValid());
    }

    @Test
    public void testDefaultFieldValues() {
        AiCommand cmd = new AiCommand();
        assertEquals(0, cmd.datetime);
        assertEquals(-1, cmd.camera);
        assertEquals(0, cmd.durationSec);
        assertEquals("", cmd.rawText);
        assertEquals("", cmd.errorMessage);
    }
}
