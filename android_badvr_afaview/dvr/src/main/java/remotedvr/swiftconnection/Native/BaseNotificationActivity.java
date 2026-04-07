package remotedvr.swiftconnection.Native;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AlertDialog.Builder;
import androidx.fragment.app.FragmentActivity;

import com.icatchinc.dvr.library.R;

import remotedvr.swiftconnection.Notification.NotificationDialog;
import remotedvr.swiftconnection.dvr.DVRHosts;



public class BaseNotificationActivity extends FragmentActivity implements INotification {
    protected static final String TAG = BaseNotificationActivity.class.getName();

    protected boolean mHasNotification = false;

    public static final int NOTIFICATION_PLAY_CONFIRM = 0x1105;

    public static final int MESSAGE_DIALOG_SHOW = 0x00b0;
    public static final int MESSAGE_DIALOG_DISMISS = 0x00b1;
    public static final int MESSAGE_DIALOG_SET_MESSAGE = 0x00b2;
    public static final int PROGRESS_SHOW = 0x00b3;
    public static final int PROGRESS_DISMISS = 0x00b4;

    /**
     * Phase 3: Senior mode applies a global font scale to ALL text in every
     * activity / dialog. Reads the same "ui_mode_prefs" / "ui_mode" key used
     * by MainActivity.applySeniorMode() so the two stay in sync.
     */
    @Override
    protected void attachBaseContext(Context newBase) {
        Context ctx = newBase;
        try {
            boolean isSenior = "senior".equals(
                    newBase.getSharedPreferences("ui_mode_prefs", Context.MODE_PRIVATE)
                            .getString("ui_mode", "normal"));
            if (isSenior) {
                Configuration config = new Configuration(newBase.getResources().getConfiguration());
                config.fontScale = Math.max(config.fontScale, 1.0f) * 1.3f;
                ctx = newBase.createConfigurationContext(config);
            }
        } catch (Exception e) {
            // fall through with original context
        }
        super.attachBaseContext(ctx);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        // Scenario:
        // 1) Launch activity from notification -> click HOME to background (here onPause invoked
        // and not call onDestroy())
        // -> launch activity from home screen's icon
        //
        // 2) Launch by clicking notification in the status bar
        //
        // The activity will not be created but invoked onNewIntent() -> onResume() 
        try {
            if (null != intent)
                setIntent(intent); // MUST to call to hold the new intent for following getIntent()
            mHasNotification = true;
        } catch (Exception e) {
            e.printStackTrace();
            mHasNotification = false;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (mHasNotification == true) {
            mHasNotification = false;
            setIntent(new Intent());
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        for (int i = 0; i < mNotifications.size(); i++) {
            AlertDialog dialog = mNotifications.get(i);
            if (dialog.isShowing())
                dialog.dismiss();
            dialog = null;
        }
        //andi115+ intent
        mNotifications.clear();
    }

    ///////////// INotification ///////////////

    @Override
    public void onNotificationConfirm(final Intent intent, Context context, @NonNull final Class<?> cls) {
        Bundle bundle = intent.getExtras();
        AlertDialog dialog = null;
        if (bundle.getBoolean(INotification.NotificationFromCloud)) {
            // get push notification from cloud servers
            dialog = createDialog4Cloud(context, intent);
        } else {
            // get error from peer
            dialog = createDialog4Peer(context, cls);
        }
        try {
            if (null != mNotifications && null != dialog)
                mNotifications.add(dialog);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void doNotification(Intent intent) {
    }


    public AlertDialog createDialog4Cloud(Context context, final Intent intent) {
        Bundle bundle = intent.getExtras();

    	/*Andi017+ S Remove deprecated*/
        try {
            if (null != context) {
                Builder bdialog = new NotificationDialog.Builder(context);

		    	/*Andi120+ S push crash on tabs activity*/
                String sAlert = (null != intent.getStringExtra(INotification.NotificationAlert)) ? bundle.getString(INotification.NotificationAlert) : getString(R.string.emptyMess);
                String sHost = (null != intent.getStringExtra(DVRHosts.DVR.HOST)) ? bundle.getString(DVRHosts.DVR.HOST) : getString(R.string.emptyHost);
                String sPort = (null != intent.getStringExtra(DVRHosts.DVR.PORT)) ? bundle.getString(DVRHosts.DVR.PORT) : getString(R.string.emptyPort);

                StringBuilder sb = new StringBuilder();
                sb.append(sAlert);
                if (getResources().getBoolean(R.bool.showDefaultNotifiation))
                    sb.append("\n").append(getString(R.string.connectTo))
                            .append(sHost).append(":")
                            .append(sPort).append("?");
                /*Andi120+ E push crash on tabs activity*/

                bdialog.setMessage(sb.toString());
                bdialog.setTitle(getString(R.string.notification));

                bdialog.setPositiveButton(getString(R.string.ok),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                // the notified DVR is the same as the now one, go to play direction
                                // otherwise, (re)connect

                                doNotification(intent);
                                dialog.dismiss();
                            }
                        });
                bdialog.setNegativeButton(getString(R.string.cancel),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                            }
                        });
                AlertDialog dialog = bdialog.create();
        /*Andi017+ E Remove deprecated*/

                dialog.show();
                return dialog;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public AlertDialog createDialog4Peer(final Context context, @NonNull final Class<?> cls) {
    	/*Andi017+ S Remove deprecated*/
        Builder bdialog = new NotificationDialog.Builder(context);

        String msg = context.getString(R.string.errorOccured);

        bdialog.setMessage(msg);
        bdialog.setTitle(getString(R.string.notification));

        bdialog.setPositiveButton(getString(R.string.ok),
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        Intent intent = new Intent();
                        intent.setClass(context, cls);
                        intent.putExtra(INotification.NotificationFinish, true);
                        startActivity(intent);
                    }
                });
        AlertDialog dialog = bdialog.create();
    	/*Andi017+ E Remove deprecated*/

        dialog.show();
        return dialog;
    }
}
