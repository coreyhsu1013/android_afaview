package com.icatchinc.dvr.ai;

import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Tests the AiCommandService contract through LocalCommandParser.
 * Verifies callback behavior and threading contract.
 */
public class AiCommandServiceContractTest {

    @Test
    public void testCallbackIsInvoked() throws InterruptedException {
        AiCommandService service = new LocalCommandParser();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean called = new AtomicBoolean(false);

        service.parseCommand("截圖", new AiCommandService.CommandCallback() {
            @Override
            public void onResult(AiCommand command) {
                called.set(true);
                latch.countDown();
            }

            @Override
            public void onError(String errorMessage) {
                called.set(true);
                latch.countDown();
            }
        });

        assertTrue("Callback must be invoked", latch.await(1, TimeUnit.SECONDS));
        assertTrue(called.get());
    }

    @Test
    public void testOnlyOneCallbackInvoked() throws InterruptedException {
        AiCommandService service = new LocalCommandParser();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> callbackType = new AtomicReference<>();

        service.parseCommand("截圖", new AiCommandService.CommandCallback() {
            @Override
            public void onResult(AiCommand command) {
                callbackType.set("result");
                latch.countDown();
            }

            @Override
            public void onError(String errorMessage) {
                callbackType.set("error");
                latch.countDown();
            }
        });

        latch.await(1, TimeUnit.SECONDS);
        assertEquals("result", callbackType.get());
    }

    @Test
    public void testNullInputCallsError() throws InterruptedException {
        AiCommandService service = new LocalCommandParser();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> callbackType = new AtomicReference<>();

        service.parseCommand(null, new AiCommandService.CommandCallback() {
            @Override
            public void onResult(AiCommand command) {
                callbackType.set("result");
                latch.countDown();
            }

            @Override
            public void onError(String errorMessage) {
                callbackType.set("error");
                latch.countDown();
            }
        });

        latch.await(1, TimeUnit.SECONDS);
        assertEquals("error", callbackType.get());
    }

    @Test
    public void testUnrecognizedTextReturnsResult() throws InterruptedException {
        // Unrecognized text should still call onResult with UNKNOWN action,
        // not onError — onError is for system failures
        AiCommandService service = new LocalCommandParser();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<AiCommand> cmdRef = new AtomicReference<>();

        service.parseCommand("阿巴阿巴", new AiCommandService.CommandCallback() {
            @Override
            public void onResult(AiCommand command) {
                cmdRef.set(command);
                latch.countDown();
            }

            @Override
            public void onError(String errorMessage) {
                latch.countDown();
            }
        });

        latch.await(1, TimeUnit.SECONDS);
        assertNotNull(cmdRef.get());
        assertEquals(AiCommand.Action.UNKNOWN, cmdRef.get().action);
        assertFalse(cmdRef.get().isValid());
    }

    @Test
    public void testAllActionTypesReturnValid() throws InterruptedException {
        AiCommandService service = new LocalCommandParser();

        String[] inputs = {
                "播放昨天下午3點",   // PLAYBACK
                "切到第2台攝影機",   // SWITCH_CAMERA
                "開門",              // RELAY_ACTIVATE
                "即時影像",          // LIVE
                "截圖",              // SNAPSHOT
                "下載",              // DOWNLOAD
        };

        AiCommand.Action[] expectedActions = {
                AiCommand.Action.PLAYBACK,
                AiCommand.Action.SWITCH_CAMERA,
                AiCommand.Action.RELAY_ACTIVATE,
                AiCommand.Action.LIVE,
                AiCommand.Action.SNAPSHOT,
                AiCommand.Action.DOWNLOAD,
        };

        for (int i = 0; i < inputs.length; i++) {
            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<AiCommand> ref = new AtomicReference<>();
            final int idx = i;

            service.parseCommand(inputs[i], new AiCommandService.CommandCallback() {
                @Override
                public void onResult(AiCommand command) {
                    ref.set(command);
                    latch.countDown();
                }

                @Override
                public void onError(String errorMessage) {
                    fail("Input '" + inputs[idx] + "' should not error");
                    latch.countDown();
                }
            });

            assertTrue(latch.await(1, TimeUnit.SECONDS));
            assertNotNull("Result for '" + inputs[i] + "' should not be null", ref.get());
            assertEquals("Input '" + inputs[i] + "' should map to " + expectedActions[i],
                    expectedActions[i], ref.get().action);
            assertTrue("Input '" + inputs[i] + "' should be valid", ref.get().isValid());
        }
    }
}
