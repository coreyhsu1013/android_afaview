package com.icatchinc.dvr.Services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.icatchinc.dvr.LineNotifyHelper;
import com.icatchinc.dvr.MyApplication;
import com.icatchinc.dvr.R;

import java.util.Random;

import remotedvr.swiftconnection.Native.INotification;
import remotedvr.swiftconnection.Native.PushNotificationWatchType;
import remotedvr.swiftconnection.Notification.Notification;
import remotedvr.swiftconnection.dvr.AppUtility;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.DVRHosts;
import remotedvr.swiftconnection.push.GooglePush;
import remotedvr.swiftconnection.push.PushMessage;
import remotedvr.swiftconnection.push.PushPreference;

public class BaseFCMService extends FirebaseMessagingService {
    static String TAG = "__FCMService__";

    private final static String NOTIFICATION_CHANNEL_ID = "swiftconnection_nc_id";
    private final static String NOTIFICATION_CHANNEL_NAME = "swiftconnection_nc_name";

    private static final String REMOTE_MESSAGE_SUBSCRIPTIONS_KEY = "currentStatus";

    public BaseFCMService() {
        super();
    }

    @Override
    public void onNewToken(String token) {
        Log.e(TAG, "refresh token:" + token);

        // persist register id
        PushPreference pushPreference = new PushPreference(this);
        pushPreference.setRegisterId(token);

        Intent intent = new Intent(GooglePush.ACTION_GCM_REGISTER);
        intent.putExtra(GooglePush.GCM_REGISTER_ID, token);

        Log.d(TAG, "[token] " + token);
        try {
            sendBroadcast( intent );
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }
    }

    /*
    public void onNewToken(String token) {
        Log.e(TAG, "refresh token:" + token);

        // persist register id
        PushPreference pushPreference = new PushPreference(this);
        pushPreference.setRegisterId(token);

        Intent intent = new Intent(GooglePush.ACTION_GCM_REGISTER);
        intent.putExtra(GooglePush.GCM_REGISTER_ID, token);
        sendBroadcast(intent);

        sendRegistrationToServer(token);
    }
    */

    /**
     * Persist token to servers.
     */
    private void sendRegistrationToServer(@Nullable String token) {
        if (token != null) {
            ((MyApplication) getApplication()).getRepository().registerInstanceId(token);
            // No need to unregister the previous Instance ID token because the server
            // automatically removes invalidated tokens.
        }
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        try{
            PushMessage pm = new PushMessage(remoteMessage.getData());
            Log.d(TAG, "[onMessageReceived] " + pm.toString());
            sendNotification(pm);
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }
    }
    /*
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        PushMessage pm = new PushMessage(remoteMessage.getData());
        Log.d(TAG, "[onMessageReceived] " + pm.toString());
        sendNotification(pm);

        Map<String, String> data = remoteMessage.getData();
        if (!data.isEmpty()) {
            List<SubscriptionStatus> result = null;
            if (data.containsKey(REMOTE_MESSAGE_SUBSCRIPTIONS_KEY)) {
                result = SubscriptionStatus
                        .listFromJsonString(data.get(REMOTE_MESSAGE_SUBSCRIPTIONS_KEY));
            }
            if (result == null) {
                Log.e(TAG, "Invalid subscription data");
            } else {
                ((MyApplication) getApplication()).getRepository().updateSubscriptionsFromNetwork(result);
            }
        }
    }
    */

    protected final int m_nPreAlarm = 3;                ///3 second before

    private void sendNotification(PushMessage message) {
        Random r = new Random();
        int notifyId = r.nextInt(800000);


        try {
            DVRApplication app = (DVRApplication) getApplication();
            Uri uri = app.getURIByUuid(message.uuid);

            // find matched dvr
            Cursor c = getContentResolver().query(uri, null, null, null, null);
            if (!c.moveToFirst()) {
                // if the device isn't on the DVR list, do nothing
                Log.i(TAG, "no match device on the list, uuid=" + message.uuid);
                return;
            }


            // add to notification history
            getContentResolver().insert(
                    ((DVRApplication) getApplication()).getNotifURI(),
                    packToContentValues(
                            Integer.toString(c.getInt(c.getColumnIndex(DVRHosts.DVR._ID))),   // dvrId,
                            message.alert, Long.toString(message.datetime),                   // alert, dateTime
                            message.uuid, Integer.toString(message.channel), uri.toString(),  // uuid, ch, uri
                            c.getString(c.getColumnIndex(DVRHosts.DVR.HOST)),                 // host
                            c.getString(c.getColumnIndex(DVRHosts.DVR.PORT)),                 // port
                            "", "")                                                // op1, op2
            );

            ///////////////////////////////////////////////////////

            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID);

            // set notification title
            String title = getString(R.string.appName) + c.getString(c.getColumnIndex(DVRHosts.DVR.NAME));
            builder.setContentTitle(title);


            switch (message.type.getType()) {
                case PushNotificationWatchType.Type_Live:
                case PushNotificationWatchType.Type_Play:
                    builder.setContentInfo(message.type.toString());
                    break;
            }

            builder.setContentText(message.alert);
            builder.setTicker(message.alert);
            builder.setSmallIcon(R.drawable.ic_launcher_actionbar); // MUST set to enable NotificationManager.notify()

            boolean[] isForeground = new boolean[]{false};
            int[] flag = new int[]{Intent.FLAG_ACTIVITY_NEW_TASK};
            ComponentName component = AppUtility.getApplicationStatus(this, isForeground, flag);

            Intent notifyIntent = new Intent();
            notifyIntent.setComponent(component);


            notifyIntent.putExtra(DVRHosts.DVR._ID, Integer.toString(c.getInt(c.getColumnIndex(DVRHosts.DVR._ID))));
            notifyIntent.putExtra(DVRHosts.DVR.USER, c.getString(c.getColumnIndex(DVRHosts.DVR.USER)));
            notifyIntent.putExtra(DVRHosts.DVR.PASSWORD, c.getString(c.getColumnIndex(DVRHosts.DVR.PASSWORD)));
            notifyIntent.putExtra(DVRHosts.DVR.HOST, c.getString(c.getColumnIndex(DVRHosts.DVR.HOST)));
            notifyIntent.putExtra(DVRHosts.DVR.PORT, c.getString(c.getColumnIndex(DVRHosts.DVR.PORT)));
            String sMethod = c.getString(c.getColumnIndex(DVRHosts.DVR.TYPE));

            if (sMethod != null && !sMethod.equals(""))
                notifyIntent.putExtra(DVRHosts.DVR.TYPE, sMethod);
            else
                notifyIntent.putExtra(DVRHosts.DVR.TYPE, getResources().getString(R.string.connectDVR));


            notifyIntent.putExtra(INotification.NotificationFromCloud, true);
            notifyIntent.putExtra(INotification.NotificationWatchChannel, message.channel);

            long lPreAlarm = message.datetime - m_nPreAlarm;
            notifyIntent.putExtra(INotification.NotificationWatchDateTime, lPreAlarm);
            notifyIntent.putExtra(INotification.NotificationId, notifyId);
            notifyIntent.putExtra(INotification.NotificationWatchType, message.type.getType());
            notifyIntent.putExtra(INotification.NotificationAlert, message.alert);

            notifyIntent.setFlags(flag[0]);

            if (isForeground[0]) {
                // send notification to both the program and status bar
                startActivity(notifyIntent);
            }


            //
            // the application is on background, send notification to status bar
            //
            switch (message.type.getType()) {

                case PushNotificationWatchType.Type_Live:
                case PushNotificationWatchType.Type_Play: {
                    notifyIntent.setClassName(getResources().getString(R.string.rootPackName), "com.icatchinc.dvr.Activities.MainActivity");



                    PendingIntent pendingIntent;
                    PendingIntent resultPendingIntent;
                    //if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.S)
                    //{
                    resultPendingIntent = PendingIntent.getActivity(
                            this,
                            notifyId,                     // request code MUST be different.
                            // if it's the same value, only one intent is to be received
                            // for multiple notifications to launch activity.
                            // scenario: we got three notifications on notification bar
                            // not matter which notification was clicked with different
                            // passed notifyId to notify(), only the first of
                            // there notification is able to launch activity
                            notifyIntent,
                            PendingIntent.FLAG_ONE_SHOT|PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
                        /*
                    }
                    else
                    {
                        resultPendingIntent = PendingIntent.getActivity(
                                this,
                                notifyId,                     // request code MUST be different.
                                // if it's the same value, only one intent is to be received
                                // for multiple notifications to launch activity.
                                // scenario: we got three notifications on notification bar
                                // not matter which notification was clicked with different
                                // passed notifyId to notify(), only the first of
                                // there notification is able to launch activity
                                notifyIntent,
                                PendingIntent.FLAG_ONE_SHOT);
                    }*/

                    builder.setContentIntent(resultPendingIntent);
                    builder.setAutoCancel(true); // MUST add PendingIntent to enable
                }
                break;
            }
            builder.setDefaults(android.app.Notification.DEFAULT_VIBRATE | android.app.Notification.DEFAULT_SOUND);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    NotificationChannel channel = new NotificationChannel(NOTIFICATION_CHANNEL_ID,
                            NOTIFICATION_CHANNEL_NAME,
                            NotificationManager.IMPORTANCE_DEFAULT);
                    channel.setDescription("Channel description");
                    channel.enableVibration(true);
                    notificationManager.createNotificationChannel(channel);

                } catch (NullPointerException e) {
                    e.printStackTrace();
                    Log.e(TAG, "[initNotificationChannel] ERROR: " + e.getMessage());
                }
            }

            android.app.Notification n = builder.build();
            notificationManager.notify(notifyId, n);

            // Phase 3: Forward notification to LINE
            LineNotifyHelper lineHelper = new LineNotifyHelper(this);
            if (lineHelper.isEnabled() && lineHelper.hasToken()) {
                String lineMsg = "\n" + title + "\n" + message.alert;
                lineHelper.sendNotificationAsync(lineMsg);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "[sendNotification] ERROR: " + e.getMessage());
        }
    }

    /*
    private void sendNotification(PushMessage message) {
        Random r = new Random();
        int notifyId = r.nextInt(800000);


        try {
            DVRApplication app = (DVRApplication) getApplication();
            Uri uri = app.getURIByUuid(message.uuid);

            // find matched dvr
            Cursor c = getContentResolver().query(uri, null, null, null, null);
            if (!c.moveToFirst()) {
                // if the device isn't on the DVR list, do nothing
                Log.i(TAG, "no match device on the list, uuid=" + message.uuid);
                return;
            }


            // add to notification history
            getContentResolver().insert(
                    ((DVRApplication) getApplication()).getNotifURI(),
                    packToContentValues(
                            Integer.toString(c.getInt(c.getColumnIndex(DVRHosts.DVR._ID))),   // dvrId,
                            message.alert, Long.toString(message.datetime),                   // alert, dateTime
                            message.uuid, Integer.toString(message.channel), uri.toString(),  // uuid, ch, uri
                            c.getString(c.getColumnIndex(DVRHosts.DVR.HOST)),                 // host
                            c.getString(c.getColumnIndex(DVRHosts.DVR.PORT)),                 // port
                            "", "")                                                // op1, op2
            );

            ///////////////////////////////////////////////////////

            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID);

            // set notification title
            String title = getString(R.string.appName) + c.getString(c.getColumnIndex(DVRHosts.DVR.NAME));
            builder.setContentTitle(title);


            switch (message.type.getType()) {
                case PushNotificationWatchType.Type_Live:
                case PushNotificationWatchType.Type_Play:
                    builder.setContentInfo(message.type.toString());
                    break;
            }

            builder.setContentText(message.alert);
            builder.setTicker(message.alert);
            builder.setSmallIcon(R.drawable.ic_launcher_actionbar); // MUST set to enable NotificationManager.notify()

            boolean[] isForeground = new boolean[]{false};
            int[] flag = new int[]{Intent.FLAG_ACTIVITY_NEW_TASK};
            ComponentName component = AppUtility.getApplicationStatus(this, isForeground, flag);

            Intent notifyIntent = new Intent();
            notifyIntent.setComponent(component);


            notifyIntent.putExtra(DVRHosts.DVR._ID, Integer.toString(c.getInt(c.getColumnIndex(DVRHosts.DVR._ID))));
            notifyIntent.putExtra(DVRHosts.DVR.USER, c.getString(c.getColumnIndex(DVRHosts.DVR.USER)));
            notifyIntent.putExtra(DVRHosts.DVR.PASSWORD, c.getString(c.getColumnIndex(DVRHosts.DVR.PASSWORD)));
            notifyIntent.putExtra(DVRHosts.DVR.HOST, c.getString(c.getColumnIndex(DVRHosts.DVR.HOST)));
            notifyIntent.putExtra(DVRHosts.DVR.PORT, c.getString(c.getColumnIndex(DVRHosts.DVR.PORT)));
            String sMethod = c.getString(c.getColumnIndex(DVRHosts.DVR.TYPE));
            if (sMethod != null && !sMethod.equals(""))
                notifyIntent.putExtra(DVRHosts.DVR.TYPE, sMethod);
            else
                notifyIntent.putExtra(DVRHosts.DVR.TYPE, getResources().getString(R.string.connectDVR));


            notifyIntent.putExtra(INotification.NotificationFromCloud, true);
            notifyIntent.putExtra(INotification.NotificationWatchChannel, message.channel);

            long lPreAlarm = message.datetime - m_nPreAlarm;
            notifyIntent.putExtra(INotification.NotificationWatchDateTime, lPreAlarm);
            notifyIntent.putExtra(INotification.NotificationId, notifyId);
            notifyIntent.putExtra(INotification.NotificationWatchType, message.type.getType());
            notifyIntent.putExtra(INotification.NotificationAlert, message.alert);

            notifyIntent.setFlags(flag[0]);

            if (isForeground[0]) {
                // send notification to both the program and status bar
                startActivity(notifyIntent);
            }


            //
            // the application is on background, send notification to status bar
            //
            switch (message.type.getType()) {

                case PushNotificationWatchType.Type_Live:
                case PushNotificationWatchType.Type_Play: {
                    notifyIntent.setClassName(getResources().getString(R.string.rootPackName), "com.icatchinc.dvr.Activities.MainActivity");

                    PendingIntent resultPendingIntent = PendingIntent.getActivity(
                            this,
                            notifyId,                     // request code MUST be different.
                            // if it's the same value, only one intent is to be received
                            // for multiple notifications to launch activity.
                            // scenario: we got three notifications on notification bar
                            // not matter which notification was clicked with different
                            // passed notifyId to notify(), only the first of
                            // there notification is able to launch activity
                            notifyIntent,
                            PendingIntent.FLAG_ONE_SHOT);


                    builder.setContentIntent(resultPendingIntent);
                    builder.setAutoCancel(true); // MUST add PendingIntent to enable
                }
                break;
            }
            builder.setDefaults(android.app.Notification.DEFAULT_VIBRATE | android.app.Notification.DEFAULT_SOUND);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    NotificationChannel channel = new NotificationChannel(NOTIFICATION_CHANNEL_ID,
                            NOTIFICATION_CHANNEL_NAME,
                            NotificationManager.IMPORTANCE_DEFAULT);
                    channel.setDescription("Channel description");
                    channel.enableVibration(true);
                    if (notificationManager != null) {
                        notificationManager.createNotificationChannel(channel);
                    }

                } catch (NullPointerException e) {
                    e.printStackTrace();
                    Log.e(TAG, "[initNotificationChannel] ERROR: " + e.getMessage());
                }
            }

            android.app.Notification n = builder.build();
            if (notificationManager != null) {
                notificationManager.notify(notifyId, n);
            }


        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "[sendNotification] ERROR: " + e.getMessage());
        }
    }
    */

    protected ContentValues packToContentValues(String dvrId, String alert, String dateTime, String uuid,
                                                String ch, String uri, String host, String port,
                                                String op1, String op2) {
        ContentValues values = new ContentValues();
        values.put(Notification.ALERT, alert);
        values.put(Notification.DATETIME, dateTime);
        values.put(Notification.UUID, uuid);
        values.put(Notification.CH, ch);
        values.put(Notification.URI, uri);
        values.put(Notification.HOST, host);
        values.put(Notification.PORT, port);
        values.put(Notification.OP1, op1);
        values.put(Notification.OP2, op2);
        return values;
    }


}
