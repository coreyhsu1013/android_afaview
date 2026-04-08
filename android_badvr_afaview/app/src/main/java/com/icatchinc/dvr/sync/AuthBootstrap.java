package com.icatchinc.dvr.sync;

import android.content.Context;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;

import remotedvr.swiftconnection.push.PushPreference;

/**
 * Email-pipeline: ensures the app is signed in to Firebase Auth (anonymously)
 * so DeviceSyncService can write under /users/{uid}. Without this, every
 * upload silently no-ops because currentUser is null.
 *
 * On first successful sign-in, mirrors all existing local DVRs and the
 * cached FCM token to RTDB so the VPS parser can immediately find the user.
 */
public final class AuthBootstrap {

    private static final String TAG = "AuthBootstrap";

    private AuthBootstrap() {}

    public static void ensureSignedIn(Context ctx) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            // Already signed in — still make sure RTDB is in sync (cheap).
            syncAfterSignIn(ctx.getApplicationContext());
            return;
        }
        auth.signInAnonymously()
                .addOnSuccessListener(result -> {
                    Log.i(TAG, "anonymous sign-in ok uid="
                            + (result.getUser() == null ? "?" : result.getUser().getUid()));
                    syncAfterSignIn(ctx.getApplicationContext());
                })
                .addOnFailureListener(e -> Log.e(TAG, "anonymous sign-in failed: " + e));
    }

    private static void syncAfterSignIn(Context appCtx) {
        try {
            DeviceSyncManager.pushAllLocalToRemote(appCtx);
            String fcm = new PushPreference(appCtx).getRegisterId();
            if (fcm != null && !fcm.isEmpty()) {
                DeviceSyncService.uploadFcmToken(fcm);
            }
        } catch (Throwable t) {
            Log.e(TAG, "syncAfterSignIn failed: " + t);
        }
    }
}
