package remotedvr.swiftconnection.dvr;

import android.content.ComponentName;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import remotedvr.swiftconnection.connection.ReconnectBackoff;

import androidx.multidex.MultiDexApplication;

import com.icatchinc.dvr.library.R;

import remotedvr.swiftconnection.AudioRender;
import remotedvr.swiftconnection.GLPanel;
import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.Native.INotification;
import remotedvr.swiftconnection.Native.LibMedia.MediaDispatcher;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Stream.PeerStream;


public class DVRApplication extends MultiDexApplication {
    public static final String TAG = DVRApplication.class.getName();

    public Peer mPeer;

    // live stream shared across activities
    public PeerStream mStream;
    public MediaDispatcher mDispatcher;
    public AudioRender mAudioRender;
    public Preference mPreference;
    public Event mEvent;
    boolean         mIsGotoLoginPage = true;
    boolean         mExit            = false;

    //andi025+ socket reconnect
    int				m_nRetry = 0;		///retry counter (legacy, kept for API compat)
    int				m_nRetryTimes = 3;	///retry max

    // Spec 7.2: exponential backoff 2s / 4s / 8s then give up. The
    // Handler targets the main looper because OnErrorOccured() is
    // called from the PeerStream native callback thread and we need
    // to postDelayed the re-launch intent.
    private final ReconnectBackoff mBackoff = new ReconnectBackoff();
    private final Handler mReconnectHandler = new Handler(Looper.getMainLooper());
    public String			m_sLastID = null;
    public String			m_sLastName = null;
    public String			m_sLastUser = null;
    public String			m_sLastHost = null;
    public String			m_sLastPort = null;
    public String			m_sLastPass = null;

    //Andi109+ Onvif
    public String			m_sLastMethod = null;

    public boolean			m_bErrOccurred = false;

    //andi105+ notif crash
    public boolean		m_bForceNoDisconnect = false;

    public boolean		m_bConnected = false;

    // Bug fix (Step 18/19): rely on ConnectivityManager for sub-second
    // disconnect detection instead of waiting for the native SDK's TCP
    // keepalive timeout (30-60s). Registered in onCreate, drops when the
    // OS reports no usable network and we still think we're connected.
    private ConnectivityManager.NetworkCallback mNetCallback;
    private volatile boolean mHasUsableNetwork = true;

    @Override
    public void onCreate() {
        super.onCreate();
        registerNetworkWatchdog();
    }

    private void registerNetworkWatchdog() {
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            NetworkRequest req = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();
            mNetCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    mHasUsableNetwork = true;
                    Log.d("Reconnect", "network available " + network);
                }
                @Override
                public void onLost(Network network) {
                    mHasUsableNetwork = false;
                    Log.d("Reconnect", "network lost " + network
                            + " connected=" + m_bConnected);
                    triggerReconnectIfConnected("network-lost");
                }
                @Override
                public void onCapabilitiesChanged(Network network,
                        NetworkCapabilities caps) {
                    boolean ok = caps != null
                            && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
                    if (!ok && mHasUsableNetwork) {
                        Log.d("Reconnect", "capabilities dropped INTERNET");
                        mHasUsableNetwork = false;
                        triggerReconnectIfConnected("caps-no-internet");
                    } else if (ok) {
                        mHasUsableNetwork = true;
                    }
                }
            };
            cm.registerNetworkCallback(req, mNetCallback);
            Log.d("Reconnect", "network watchdog registered");
        } catch (Throwable t) {
            Log.w("Reconnect", "watchdog register failed: " + t.getMessage());
        }
    }

    /**
     * Bug fix (Step 18/19): unified entry for anyone who detects a
     * disconnect (NetworkCallback, autoquality stall, stream error) so we
     * don't fire multiple reconnect intents in parallel.
     */
    public void triggerReconnectIfConnected(String reason) {
        if (!m_bConnected) {
            Log.d("Reconnect", "skip (" + reason + "): not connected");
            return;
        }
        Log.i("Reconnect", "trigger reason=" + reason);
        m_bConnected = false;
        mReconnectHandler.post(this::OnErrorOccured);
    }

    public static int GetAvailableProcessorNumber() {
        return Runtime.getRuntime().availableProcessors();
    }

    public void setPeer(Peer mPeer) {
        this.mPeer = mPeer;
    }

    public void setStream(PeerStream mStream) {
        this.mStream = mStream;
    }

    public void setDispatcher(MediaDispatcher mDispatcher) {
        this.mDispatcher = mDispatcher;
    }

    public void setAudioRender(AudioRender mAudioRender) {
        this.mAudioRender = mAudioRender;
    }

    public Peer getPeer() {
        return mPeer;
    }

    public PeerStream getStream() {
        return mStream;
    }

    public MediaDispatcher getDispatcher() {
        return mDispatcher;
    }

    public Preference getPreference() {
        return mPreference;
    }

    public AudioRender getAudioRender() {
        return mAudioRender;
    }

    public Event getEvent() {
        return mEvent;
    }

    public void createPeer() {
        synchronized (this) {
            mPeer = new Peer();
        }
    }

    public void createPeer(DeviceType type) {
        synchronized (this) {
            mPeer = new Peer(type.getId());
        }
    }

    public void disposePeer() {
        synchronized (this) {
            mPeer.release();
            mPeer = null;
        }
    }

    public void createPreference() {
        synchronized (this) {
            mPreference = new Preference();
        }
    }

    public void createLiveStream(DeviceType method) {
        synchronized (this) {
            mStream = null;
            mStream = new PeerStream(getApplicationContext(), method.ordinal());
            mPeer.createLiveStream(getResources().getBoolean(R.bool.isSupportedCapital), mStream);
            mStream.setActive(0); // for onvif
        }
    }

    public void createMediaDispatcher(int channles, int core, GLPanel glview, AudioRender audio) {
        synchronized (this) {
            try {
                if (glview == null) {
                    Log.i(TAG, "glview is null");
                    throw new NullPointerException("GLPanel is null");
                }
                if (audio == null) {
                    Log.i(TAG, "audio is null");
                    throw new NullPointerException("AudioRender is null");
                }
                mDispatcher = null;
                mDispatcher = new MediaDispatcher(channles, core, glview.getRender(), audio);
            }

            catch (NullPointerException e) {
                Log.e(TAG, e.getMessage());
            }
        }
    }

    public void createAudioRender() {
        synchronized (this) {
            mAudioRender = null;
            mAudioRender = new AudioRender();
        }
    }

    public void asynDisposeAll() {
        synchronized (this) {
            Log.d(TAG, "[asynDisposeAll]");
            final PeerStream stream = mStream;
            final MediaDispatcher dispachter = mDispatcher;
            final Peer peer = mPeer;
            final boolean connected = m_bConnected;
            mStream = null;
            mDispatcher = null;
            mPeer = null;
            m_bConnected = false;

            new Thread() {
                @Override
                public void run() {
                    // if not connected no need to release
                    if (stream != null/* && connected*/) {
                        stream.release();
                        Log.i(TAG, "disposeAll: stream done");
                    }
                    if (dispachter != null) {
                        dispachter.release();
                        Log.i(TAG, "disposeAll: dispatcher done");
                    }

                    if (peer != null) {
                        peer.release();
                        Log.i(TAG, "disposeAll: peer done");
                    }

                }
            }.start();
        }
    }

    public Uri getURIBase() {
        return Uri.parse("content://" + getResources().getString(R.string.providerAuthority));
    }

    public Uri getURI() {
        return Uri.parse("content://" + getResources().getString(R.string.providerAuthority) + "/" + DVRProvider.DVR_PATH);
    }

    public Uri getURIById(int id) {
        return ContentUris.withAppendedId(
                Uri.parse("content://" + getResources().getString(R.string.providerAuthority) + "/" + DVRProvider.DVR_PATH),
                id);
    }

    public Uri getURIByUuid(String uuid) {
        return Uri.parse("content://" + getResources().getString(R.string.providerAuthority) + "/" + DVRProvider.DVR_PATH_UUID + "/" + uuid);
    }

    public Uri getNotifURI() {
        return Uri.parse("content://" + getResources().getString(R.string.NotifProviderAuthority) + "/" + NotifyProvider.NOTIF_PATH);
    }

    public Uri getNotifURIByUuid(String uuid) {
        return Uri.parse("content://" + getResources().getString(R.string.NotifProviderAuthority) + "/" + NotifyProvider.NOTIF_PATH_UUID + "/" + uuid);
    }

    public Uri getMaxIdURI() {
        return Uri.parse("content://" + getResources().getString(R.string.providerAuthority) + "/" + DVRProvider.MAX_ID_PATH);
    }

    public void setGotoLoginPage(boolean value) {
        mIsGotoLoginPage = value;
    }

    public boolean getGotoLoginPage() {
        return mIsGotoLoginPage;
    }

    public boolean isExit() {
        return mExit;
    }

    //////
    public void OnErrorOccured() {
        int[] flag = new int[] { Intent.FLAG_ACTIVITY_NEW_TASK };

        ComponentName[] top = new ComponentName[1];
        if (!AppUtility.getTopActivity(this, top))
            return;

        // Spec 7.2: exponential backoff. Ask the policy for the next
        // delay; -1 means the retry budget is exhausted and we hand the
        // "connection failed / contact support" intent to MainActivity.
        final long delay = mBackoff.nextDelayMs();
        m_nRetry++; // keep legacy counter in sync for anything that reads it

        final Intent notifyIntent = new Intent();
        notifyIntent.setComponent(top[0]);

        if (delay >= 0) {
            Bundle extras = new Bundle();
            extras.putBoolean(INotification.NotificationReconnect, true);
            extras.putString(DVRHosts.DVR._ID,      m_sLastID);
            extras.putString(DVRHosts.DVR.NAME,     m_sLastName);
            extras.putString(DVRHosts.DVR.USER,     m_sLastUser);
            extras.putString(DVRHosts.DVR.HOST,     m_sLastHost);
            extras.putString(DVRHosts.DVR.PASSWORD, m_sLastPass);
            extras.putString(DVRHosts.DVR.PORT,     m_sLastPort);
            if (null != m_sLastMethod && !m_sLastMethod.equals("")) {
                extras.putString(DVRHosts.DVR.TYPE, m_sLastMethod);
            } else {
                extras.putString(DVRHosts.DVR.TYPE,
                        getResources().getString(R.string.connectDVR));
            }
            notifyIntent.putExtras(extras);
            notifyIntent.setFlags(flag[0]);
            Log.i(TAG, "[reconnect] attempt=" + mBackoff.attempt()
                    + " delay=" + delay + "ms top=" + top[0].getClassName());
            mReconnectHandler.postDelayed(() -> startActivity(notifyIntent), delay);
        } else {
            notifyIntent.putExtra(INotification.NotificationFromPeerError, true);
            notifyIntent.setFlags(flag[0]);
            Log.i(TAG, "[reconnect] exhausted, giving up");
            startActivity(notifyIntent);
        }
    }

    /**
     * Spec 7.2: call on any successful (re)connect so the next failure
     * starts from a fresh 2s delay instead of going straight to "give up".
     */
    public void resetReconnect() {
        mBackoff.reset();
        m_nRetry = 0;
    }
}
