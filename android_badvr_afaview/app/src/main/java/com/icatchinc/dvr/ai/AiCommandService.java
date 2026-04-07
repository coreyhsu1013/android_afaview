package com.icatchinc.dvr.ai;

/**
 * Abstract interface for AI command parsing.
 * Swap implementations to switch between local parser, proxy server, or direct LLM.
 */
public interface AiCommandService {

    interface CommandCallback {
        void onResult(AiCommand command);
        void onError(String errorMessage);
    }

    /**
     * Parse user natural language text into a structured AiCommand.
     * Implementations may call network APIs, so this should be called off the main thread
     * or the implementation should handle threading internally.
     */
    void parseCommand(String userText, CommandCallback callback);
}
