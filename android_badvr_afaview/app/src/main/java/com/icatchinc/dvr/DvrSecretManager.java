package com.icatchinc.dvr;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.icatchinc.dvr.sync.DeviceSyncService;

import java.security.SecureRandom;

/**
 * Email-pipeline: per-DVR 8-char secret used to build push-email address
 *   dvr-{key}-{secret}@notify.masialonline.com
 *
 * Key scheme matches {@link DeviceSyncService#makeKey}: uuid if non-empty,
 * else host_port. Secret is mirrored to RTDB at /dvr_secrets/{key} so the
 * VPS parser can validate incoming emails.
 */
public final class DvrSecretManager {

    public static final String EMAIL_DOMAIN = "notify.masialonline.com";

    private static final String PREFS_NAME = "dvr_secrets";
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int SECRET_LEN = 8;
    private static final SecureRandom RNG = new SecureRandom();

    private DvrSecretManager() {}

    public static String generateSecret() {
        StringBuilder sb = new StringBuilder(SECRET_LEN);
        for (int i = 0; i < SECRET_LEN; i++) {
            sb.append(ALPHABET.charAt(RNG.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    /** Get cached secret from SharedPreferences, or null if missing. */
    @Nullable
    public static String getCachedSecret(@NonNull Context ctx,
                                         @Nullable String uuid,
                                         @Nullable String host,
                                         @Nullable String port) {
        String key = DeviceSyncService.makeKey(uuid, host, port);
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String v = sp.getString(key, null);
        return (v == null || v.isEmpty()) ? null : v;
    }

    /**
     * Return the secret for this DVR, generating + uploading a fresh one
     * if none is cached locally.
     */
    @NonNull
    public static String getOrCreateSecret(@NonNull Context ctx,
                                           @Nullable String uuid,
                                           @Nullable String host,
                                           @Nullable String port) {
        String key = DeviceSyncService.makeKey(uuid, host, port);
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String existing = sp.getString(key, null);
        if (existing != null && !existing.isEmpty()) {
            return existing;
        }
        String secret = generateSecret();
        sp.edit().putString(key, secret).apply();
        try {
            DeviceSyncService.uploadDvrSecret(key, secret);
        } catch (Throwable t) {
            android.util.Log.e("DvrSecretManager", "[upload] " + t);
        }
        return secret;
    }

    /** Build the push-email address for this DVR. */
    @NonNull
    public static String buildEmailAddress(@NonNull Context ctx,
                                           @Nullable String uuid,
                                           @Nullable String host,
                                           @Nullable String port) {
        String key = DeviceSyncService.makeKey(uuid, host, port);
        String secret = getOrCreateSecret(ctx, uuid, host, port);
        return "dvr-" + key + "-" + secret + "@" + EMAIL_DOMAIN;
    }
}
