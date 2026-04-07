package com.icatchinc.dvr.ai;

/**
 * Structured command parsed from natural language input.
 * This is the contract between the LLM and the App.
 */
public class AiCommand {
    public enum Action {
        PLAYBACK,           // Go to recorded playback at a specific time
        LIVE,               // Switch to live view
        SWITCH_CAMERA,      // Switch to a specific camera channel
        DOWNLOAD,           // Download a clip
        RELAY_ACTIVATE,     // Activate gate/relay
        SNAPSHOT,           // Take a screenshot
        UNKNOWN             // Could not parse
    }

    public Action action = Action.UNKNOWN;
    public long datetime = 0;       // epoch millis for PLAYBACK
    public int camera = -1;         // channel number (1-based)
    public int durationSec = 0;     // for DOWNLOAD clip length
    public String rawText = "";     // original user input
    public String errorMessage = "";
    public boolean searchEvent = false;  // PLAYBACK + auto-jump to nearest event after seek

    public boolean isValid() {
        return action != Action.UNKNOWN;
    }
}
