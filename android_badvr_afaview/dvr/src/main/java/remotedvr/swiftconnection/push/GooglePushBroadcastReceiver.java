package remotedvr.swiftconnection.push;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;


public class GooglePushBroadcastReceiver extends BroadcastReceiver {

    private PushMan m_push;

    GooglePushBroadcastReceiver(PushMan push) {
        m_push = push;

    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }

        if (intent.getAction().equals(GooglePush.ACTION_GCM_REGISTER)) {
            m_push.setRegisterId(intent.getStringExtra(GooglePush.GCM_REGISTER_ID));
        }
    }
}
