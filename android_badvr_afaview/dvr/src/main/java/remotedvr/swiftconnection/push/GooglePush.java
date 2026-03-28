package remotedvr.swiftconnection.push;

import android.content.Context;
import android.content.IntentFilter;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

//import com.google.android.gcm.GCMRegistrar;


public class GooglePush extends PushMan {

    final static String TAG = "__GooglePush__";

    public static String ACTION_GCM_REGISTER = "ACTION_GCM_REGISTER";
    public static String GCM_REGISTER_ID = "gcm_r_id";

    private Context m_context;
    private GooglePushBroadcastReceiver m_receiver;
    private Object m_lock = new Object();

    public GooglePush(AppCompatActivity context) {
        super(context);
        m_receiver = new GooglePushBroadcastReceiver(this);
        m_context = context;
        m_context.registerReceiver(m_receiver, new IntentFilter(GooglePush.ACTION_GCM_REGISTER));
    }


    private void asyncFetchRegisterId() {
        new Thread() {

            @Override
            public void run() {
                Log.d(TAG, "[asyncFetchRegisterId] ");
                synchronized (m_lock) {
                    if (m_registerId != null) {
                        Log.w(TAG, "[asyncFetchRegisterId] registerId is ready");
                        return;
                    }

                    if (!isNetworkConnected()) {
                        Log.w(TAG, "[asyncFetchRegisterId] network is disconnected");
                        return;
                    }

                    try {
//                        GCMRegistrar.checkDevice(m_context);
//
//                        String id = GCMRegistrar.getRegistrationId(m_context);
//                        if (id == null || id.length() == 0) {
//                            String sSenderID = m_context.getResources().getString(R.string.gcmSenderId);
//                            GCMRegistrar.register(m_context, sSenderID);
//                            Log.d(TAG, "register gcm with senderId= " + sSenderID);
//                            return;
//                        }
//                        setRegisterId(id);
//                        Log.d(TAG, "register to gcm id " + id);

                    } catch (Exception e) {
                        e.printStackTrace();
                        Log.e(TAG, "[[register]] GCM Error: " + e.getMessage());
                    }
                }
            }
        }.start();
    }

    @Override
    public void register() {
        Log.d(TAG, "[register]");
        asyncFetchRegisterId();
    }

    @Override
    public void unregister() {
        try {
            m_context.unregisterReceiver(m_receiver);
        } catch (Exception e) {
            Log.w(TAG, "[unregister] " + e.getMessage());
        }
    }

    @Override
    public PushType getType() {
        return PushType.GOOGLE;
    }

    @Override
    protected void onNetworkConnected() {
        super.onNetworkConnected();

        if (getRegisterId() == null)
            asyncFetchRegisterId();
    }
}
