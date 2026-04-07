package com.icatchinc.dvr.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AiCommandDispatcherTest {

    private Context ctx;

    @Before
    public void setUp() {
        ctx = ApplicationProvider.getApplicationContext();
        ctx.getSharedPreferences("ai_settings", Context.MODE_PRIVATE)
                .edit().clear().commit();
    }

    @Test
    public void defaults_pointAtDeepSeek() {
        assertEquals(AiCommandDispatcher.DEFAULT_ENDPOINT,
                AiCommandDispatcher.getEndpoint(ctx));
        assertEquals(AiCommandDispatcher.DEFAULT_API_KEY,
                AiCommandDispatcher.getApiKey(ctx));
    }

    @Test
    public void endpointRoundTrip() {
        AiCommandDispatcher.setEndpoint(ctx, "https://example.com/v2");
        assertEquals("https://example.com/v2", AiCommandDispatcher.getEndpoint(ctx));
    }

    @Test
    public void apiKeyRoundTrip() {
        AiCommandDispatcher.setApiKey(ctx, "sk-newkey");
        assertEquals("sk-newkey", AiCommandDispatcher.getApiKey(ctx));
    }

    @Test
    public void getService_withDefaultEndpoint_returnsRemote() {
        // Default is non-empty → remote
        AiCommandService svc = AiCommandDispatcher.getService(ctx);
        assertTrue("expected RemoteLlmService, got " + svc.getClass().getSimpleName(),
                svc instanceof RemoteLlmService);
    }

    @Test
    public void getService_withCustomEndpoint_returnsRemote() {
        AiCommandDispatcher.setEndpoint(ctx, "https://my-llm.local/api");
        AiCommandService svc = AiCommandDispatcher.getService(ctx);
        assertTrue(svc instanceof RemoteLlmService);
    }

    @Test
    public void getService_withBlankEndpoint_fallsBackToLocal() {
        AiCommandDispatcher.setEndpoint(ctx, "   ");
        AiCommandService svc = AiCommandDispatcher.getService(ctx);
        assertTrue("expected LocalCommandParser, got " + svc.getClass().getSimpleName(),
                svc instanceof LocalCommandParser);
    }

    @Test
    public void getService_withEmptyEndpoint_fallsBackToLocal() {
        AiCommandDispatcher.setEndpoint(ctx, "");
        AiCommandService svc = AiCommandDispatcher.getService(ctx);
        assertTrue(svc instanceof LocalCommandParser);
    }

    @Test
    public void setEndpoint_persistsAcrossReads() {
        AiCommandDispatcher.setEndpoint(ctx, "https://a.b/c");
        AiCommandDispatcher.setApiKey(ctx, "k1");
        assertEquals("https://a.b/c", AiCommandDispatcher.getEndpoint(ctx));
        assertEquals("k1", AiCommandDispatcher.getApiKey(ctx));
    }
}
