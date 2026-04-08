package com.icatchinc.dvr.sync;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.DVRHosts;

/**
 * Task G — Hook points to sync the local DVR ContentProvider with Firebase RTDB.
 *
 * Policy: passwords are never uploaded. On pull, missing local entries are
 * inserted with an empty password; the user must re-enter on first connect.
 */
public final class DeviceSyncManager {

    private static final String TAG = "DeviceSyncManager";

    private DeviceSyncManager() {}

    /** Call after local insert/update. Reads the row and uploads metadata. */
    public static void onLocalDeviceChanged(Context ctx, long rowId) {
        try {
            Uri base = ((DVRApplication) ctx.getApplicationContext()).getURI();
            Uri row = android.content.ContentUris.withAppendedId(base, rowId);
            try (Cursor c = ctx.getContentResolver().query(row, null, null, null, null)) {
                if (c != null && c.moveToFirst()) {
                    DeviceSyncService.RemoteDevice d = fromCursor(c);
                    DeviceSyncService.uploadDevice(d);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "uploadDevice failed: " + e);
        }
    }

    /** Call before local delete. Uses the cursor row to compute the key. */
    public static void onLocalDeviceDeleted(Cursor beforeDelete) {
        try {
            if (beforeDelete == null) return;
            String uuid = columnString(beforeDelete, DVRHosts.DVR.UUID);
            String host = columnString(beforeDelete, DVRHosts.DVR.HOST);
            String port = columnString(beforeDelete, DVRHosts.DVR.PORT);
            DeviceSyncService.deleteDevice(uuid, host, port);
        } catch (Exception e) {
            Log.w(TAG, "deleteDevice failed: " + e);
        }
    }

    /**
     * Email-pipeline: push every local DVR to RTDB and ensure each has a secret.
     * Used after first-time anonymous sign-in so the VPS parser can find the
     * user even if devices were added before sign-in existed.
     */
    public static void pushAllLocalToRemote(Context ctx) {
        try {
            Uri base = ((DVRApplication) ctx.getApplicationContext()).getURI();
            try (Cursor c = ctx.getContentResolver().query(base, null, null, null, null)) {
                if (c == null) return;
                while (c.moveToNext()) {
                    DeviceSyncService.RemoteDevice d = fromCursor(c);
                    DeviceSyncService.uploadDevice(d);
                    com.icatchinc.dvr.DvrSecretManager.getOrCreateSecret(
                            ctx, d.uuid, d.host, d.port);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "pushAllLocalToRemote failed: " + e);
        }
    }

    /** Call after sign-in: pull remote, insert missing into local DB. */
    public static void onSignedIn(Context ctx, Runnable onFinished) {
        DeviceSyncService.pullAll(remote -> {
            try {
                mergeRemoteIntoLocal(ctx, remote);
            } catch (Exception e) {
                Log.w(TAG, "merge failed: " + e);
            }
            if (onFinished != null) onFinished.run();
        });
    }

    private static void mergeRemoteIntoLocal(Context ctx, HashMap<String, DeviceSyncService.RemoteDevice> remote) {
        Uri base = ((DVRApplication) ctx.getApplicationContext()).getURI();
        ContentResolver cr = ctx.getContentResolver();

        Set<String> localKeys = new HashSet<>();
        try (Cursor c = cr.query(base, null, null, null, null)) {
            if (c != null) {
                while (c.moveToNext()) {
                    localKeys.add(DeviceSyncService.makeKey(
                            columnString(c, DVRHosts.DVR.UUID),
                            columnString(c, DVRHosts.DVR.HOST),
                            columnString(c, DVRHosts.DVR.PORT)));
                }
            }
        }

        for (HashMap.Entry<String, DeviceSyncService.RemoteDevice> e : remote.entrySet()) {
            if (localKeys.contains(e.getKey())) continue;
            DeviceSyncService.RemoteDevice d = e.getValue();
            ContentValues v = new ContentValues();
            v.put(DVRHosts.DVR.NAME, d.name);
            v.put(DVRHosts.DVR.HOST, d.host);
            v.put(DVRHosts.DVR.PORT, d.port);
            v.put(DVRHosts.DVR.USER, d.user);
            v.put(DVRHosts.DVR.PASSWORD, ""); // must re-enter on this device
            v.put(DVRHosts.DVR.TYPE, d.type);
            v.put(DVRHosts.DVR.CHANNEL, d.channel);
            v.put(DVRHosts.DVR.VERSION, d.version);
            v.put(DVRHosts.DVR.UUID, d.uuid);
            try {
                cr.insert(base, v);
            } catch (Exception ex) {
                Log.w(TAG, "insert remote device failed: " + ex);
            }
        }
    }

    private static DeviceSyncService.RemoteDevice fromCursor(Cursor c) {
        DeviceSyncService.RemoteDevice d = new DeviceSyncService.RemoteDevice();
        d.name = columnString(c, DVRHosts.DVR.NAME);
        d.uuid = columnString(c, DVRHosts.DVR.UUID);
        d.host = columnString(c, DVRHosts.DVR.HOST);
        d.port = columnString(c, DVRHosts.DVR.PORT);
        d.user = columnString(c, DVRHosts.DVR.USER);
        d.type = columnString(c, DVRHosts.DVR.TYPE);
        int chCol = c.getColumnIndex(DVRHosts.DVR.CHANNEL);
        d.channel = chCol < 0 ? 0 : c.getInt(chCol);
        d.version = columnString(c, DVRHosts.DVR.VERSION);
        return d;
    }

    private static String columnString(Cursor c, String col) {
        int idx = c.getColumnIndex(col);
        if (idx < 0) return "";
        String v = c.getString(idx);
        return v == null ? "" : v;
    }
}
