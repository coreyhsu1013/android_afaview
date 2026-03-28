package remotedvr.swiftconnection.push;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;


abstract public class PushMan extends BroadcastReceiver {

    final String TAG = "__PushMan__";

    protected Activity m_context;
    protected String m_registerId;
    protected ConnectivityManager m_cm;

    protected PushMan(Activity context) {
        m_context = context;
        m_cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
//        m_context.registerReceiver(this, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    abstract public void register();
    abstract public void unregister();
    abstract public PushType getType();

    protected synchronized void setRegisterId(String value) {
        Log.d(TAG, "[setRegisterId] " + value);
        m_registerId = value;
        // TODO: save to preference
    }

    public synchronized String getRegisterId() {
        return m_registerId;
    }

    public boolean isNetworkConnected() {
        NetworkInfo activeNetwork = m_cm.getActiveNetworkInfo();
        return activeNetwork != null &&
                activeNetwork.isConnectedOrConnecting();
    }

    @Override
    public void onReceive(final Context context, final Intent intent) {
        if (intent == null || intent.getAction() == null)
            return;

        if (intent.getAction().equals(ConnectivityManager.CONNECTIVITY_ACTION)) {
            NetworkInfo networkInfo =
                    intent.getParcelableExtra(ConnectivityManager.EXTRA_NETWORK_INFO);

            if (networkInfo.isConnected())
                onNetworkConnected();
            else
                onNetworkDisconnected();
        }
    }

    protected void onNetworkConnected() {

    }

    protected void onNetworkDisconnected() {

    }
}
