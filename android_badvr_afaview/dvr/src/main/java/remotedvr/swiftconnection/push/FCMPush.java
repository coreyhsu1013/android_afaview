package remotedvr.swiftconnection.push;

import android.app.Activity;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;
import android.util.Log;

import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Objects;

public class FCMPush extends PushMan {

    final static String TAG = "__FCMPush__";


    private Context m_context;
    public static GooglePushBroadcastReceiver m_receiver = null;
    private PushPreference m_preference;

    public FCMPush(Activity context) {
        super( context );
        m_context = context;
        m_receiver = new GooglePushBroadcastReceiver( this );
        if (m_receiver != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                m_context.registerReceiver( m_receiver, new IntentFilter( GooglePush.ACTION_GCM_REGISTER ), Context.RECEIVER_NOT_EXPORTED );
            } else {
                m_context.registerReceiver( m_receiver, new IntentFilter( GooglePush.ACTION_GCM_REGISTER ) );
            }
            FirebaseMessaging.getInstance().getToken()
                    .addOnCompleteListener( task -> {
                        if (task.isSuccessful() && task.getResult() != null) {
                            String token = task.getResult();
                            Log.i( "FCM Token", token );
                        }
                    } );
        }
    }

    @Override
    public void register() {
        // check register id
        m_preference = new PushPreference(m_context);
        String value = m_preference.getRegisterId();
        if(Objects.nonNull( value ) && !value.trim().isEmpty()) {
            Log.d( TAG, "[register] " + value );
            setRegisterId( value );
        }

        /*
        m_preference = new PushPreference(m_context);
        String value = m_preference.getRegisterId();
        Log.d(TAG, "[register] " + value);
        setRegisterId(value);*/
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
    }
}
