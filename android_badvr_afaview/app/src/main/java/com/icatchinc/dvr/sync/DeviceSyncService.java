package com.icatchinc.dvr.sync;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

/**
 * Task G — Cloud sync of DVR device list (no passwords).
 *
 * RTDB schema:
 *   /users/{uid}/devices/{key}/{name,uuid,host,port,user,type,channel,version,updatedAt}
 *
 * Password is intentionally NOT uploaded (security policy a). After pulling on a
 * new phone, the user must re-enter the password.
 */
public final class DeviceSyncService {

    private static final String NODE_USERS = "users";
    private static final String NODE_DEVICES = "devices";

    private DeviceSyncService() {}

    /** key = uuid (if non-empty) else "host_port" sanitized for RTDB. */
    public static String makeKey(@Nullable String uuid, @Nullable String host, @Nullable String port) {
        if (uuid != null && !uuid.isEmpty()) {
            return sanitize(uuid);
        }
        return sanitize((host == null ? "" : host) + "_" + (port == null ? "" : port));
    }

    private static String sanitize(String s) {
        // RTDB keys disallow . # $ [ ] /
        return s.replaceAll("[.#$\\[\\]/]", "_");
    }

    @Nullable
    public static DatabaseReference currentUserDevicesRef() {
        DatabaseReference root = currentUserRef();
        return root == null ? null : root.child(NODE_DEVICES);
    }

    /** /users/{uid} root node, or null if not signed in. */
    @Nullable
    public static DatabaseReference currentUserRef() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return null;
        return FirebaseDatabase.getInstance()
                .getReference(NODE_USERS)
                .child(user.getUid());
    }

    /** Email-pipeline: persist FCM token at /users/{uid}/fcm_token. */
    public static void uploadFcmToken(@Nullable String token) {
        if (token == null || token.isEmpty()) return;
        DatabaseReference ref = currentUserRef();
        if (ref == null) return;
        ref.child("fcm_token").setValue(token);
    }

    /** Email-pipeline: persist per-DVR secret at /dvr_secrets/{key}. */
    public static void uploadDvrSecret(@NonNull String key, @NonNull String secret) {
        if (key.isEmpty() || secret.isEmpty()) return;
        FirebaseDatabase.getInstance()
                .getReference("dvr_secrets")
                .child(key)
                .setValue(secret);
    }

    /** Email-pipeline: persist LINE Notify token at /users/{uid}/line_notify_token. */
    public static void uploadLineNotifyToken(@Nullable String token) {
        DatabaseReference ref = currentUserRef();
        if (ref == null) return;
        // Allow clearing by passing null/empty.
        ref.child("line_notify_token").setValue(token == null ? "" : token);
    }

    /** Email-pipeline: persist notification preferences at /users/{uid}/notification_prefs. */
    public static void uploadNotificationPrefs(@NonNull Map<String, Object> prefs) {
        DatabaseReference ref = currentUserRef();
        if (ref == null) return;
        ref.child("notification_prefs").setValue(prefs);
    }

    public static void uploadDevice(@NonNull RemoteDevice d) {
        DatabaseReference ref = currentUserDevicesRef();
        if (ref == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("name", d.name);
        data.put("uuid", d.uuid);
        data.put("host", d.host);
        data.put("port", d.port);
        data.put("user", d.user);
        data.put("type", d.type);
        data.put("channel", d.channel);
        data.put("version", d.version);
        data.put("updatedAt", System.currentTimeMillis());
        ref.child(makeKey(d.uuid, d.host, d.port)).setValue(data);
    }

    public static void deleteDevice(@Nullable String uuid, @Nullable String host, @Nullable String port) {
        DatabaseReference ref = currentUserDevicesRef();
        if (ref == null) return;
        ref.child(makeKey(uuid, host, port)).removeValue();
    }

    public static void pullAll(@NonNull PullCallback callback) {
        DatabaseReference ref = currentUserDevicesRef();
        if (ref == null) {
            callback.onResult(new HashMap<>());
            return;
        }
        ref.get().addOnSuccessListener(snapshot -> {
            HashMap<String, RemoteDevice> result = new HashMap<>();
            for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                RemoteDevice d = new RemoteDevice();
                d.name = stringOf(child.child("name").getValue());
                d.uuid = stringOf(child.child("uuid").getValue());
                d.host = stringOf(child.child("host").getValue());
                d.port = stringOf(child.child("port").getValue());
                d.user = stringOf(child.child("user").getValue());
                d.type = stringOf(child.child("type").getValue());
                Object ch = child.child("channel").getValue();
                d.channel = (ch instanceof Long) ? ((Long) ch).intValue() : 0;
                d.version = stringOf(child.child("version").getValue());
                result.put(child.getKey(), d);
            }
            callback.onResult(result);
        }).addOnFailureListener(e -> callback.onResult(new HashMap<>()));
    }

    private static String stringOf(@Nullable Object o) {
        return o == null ? "" : o.toString();
    }

    public interface PullCallback {
        void onResult(@NonNull HashMap<String, RemoteDevice> remoteDevices);
    }

    /** POJO mirroring the RTDB device record (no password). */
    public static final class RemoteDevice {
        public String name = "";
        public String uuid = "";
        public String host = "";
        public String port = "";
        public String user = "";
        public String type = "";
        public int channel = 0;
        public String version = "";
    }
}
