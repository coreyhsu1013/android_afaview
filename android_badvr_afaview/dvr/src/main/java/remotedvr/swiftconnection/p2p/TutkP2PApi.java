package remotedvr.swiftconnection.p2p;

import android.util.Log;

import com.tutk.IOTC.P2PTunnelAPIs;
import com.tutk.IOTC.sP2PTunnelSessionInfo;


/**
 * Created by -_____- on 2018/3/3.
 */

public class TutkP2PApi extends IP2PApi implements P2PTunnelAPIs.IP2PTunnelCallback {
    final static String TAG = "__TutkP2PApi__";

    private P2PTunnelAPIs m_api = null;

    IP2PApi.TunnelStateChangeCallback m_callback;
    TutkP2PApi(IP2PApi.TunnelStateChangeCallback callback) {
        super(callback);
        Log.d(TAG, "[TutkP2PApi] x__x");
        m_api = new P2PTunnelAPIs(this);
    }

    int  Initialize(int maxConnectionAllowed) {
        Log.d(TAG, "[Initialize]");
        return m_api.P2PTunnelAgentInitialize(maxConnectionAllowed);
    }
    void DeInitialize() {
        Log.d(TAG, "[DeInitialize]");
        m_api.P2PTunnelAgentDeInitialize();
    }

    int  Connect(String UID, byte[] authData, int authDataLength, int[] errFromDeviceCB) {
        Log.d(TAG, "[Connect] " + UID);
        return m_api.P2PTunnelAgent_Connect(UID, authData, authDataLength, errFromDeviceCB);
    }

    int ConnectStop(String UID) {
        Log.d(TAG, "[ConnectStop] " + UID);
        return m_api.P2PTunnelAgent_Connect_Stop(UID);
    }

    int Disconnect(int SID) {
        Log.d(TAG, "[Disconnect] " + SID);
        return m_api.P2PTunnelAgent_Disconnect(SID);
    }

    int PortMapping(int SID, int localPort, int remotePort) {
        Log.d(TAG, "[PortMapping] " + SID + ", localPort: " + localPort +", remotePort: " + remotePort);
        return m_api.P2PTunnelAgent_PortMapping(SID, localPort, remotePort);
    }

    void StopPortMapping(int index) {
        Log.d(TAG, "[StopPortMapping] " + index);
        m_api.P2PTunnelAgent_StopPortMapping(index);
    }

    int StopPortMapping_byIndexArray(int[] indexArray, int indexNum) {
        Log.d(TAG, "[StopPortMapping_byIndexArray] indexNum" + indexNum);
        return m_api.P2PTunnelAgent_StopPortMapping_byIndexArray(indexArray, indexNum);
    }

    int SetBufSize(int SID, int size) {
        Log.d(TAG, "[SetBufSize] " + SID + ", size= " + size);
        return m_api.P2PTunnel_SetBufSize(SID, size);
    }

    @Override
    int GetVersion() {
        return P2PTunnelAPIs.P2PTunnel_Version();
    }

    byte[] getUserAuthorizedData() {
        String sUsername = "Tutk.com", sPassword = "P2P Platform";
        if (sUsername.length() < 64) {
            for (int i = 0; sUsername.length() < 64; i++)
                sUsername += "\0";
        }
        if (sPassword.length() < 64) {
            for (int i = 0; sPassword.length() < 64; i++)
                sPassword += "\0";
        }
        return (sUsername + sPassword).getBytes();
    }
    /////////////////////////

    public P2PApi api() {
        return P2PApi.TUTK;
    }

    @Override
    public void onTunnelStatusChanged(int nErrCode, int nSID) {
        if (m_callback != null)
            m_callback.onTunnelStatusChanged(nErrCode, nSID);
    }

    @Override
    public int onTunnelSessionInfoChanged(sP2PTunnelSessionInfo object) {
        if (m_callback != null)
            m_callback.onTunnelSessionInfoChanged(object);
        return 0;
    }

    @Override
    public int getHTTPPort(int sid) {
        throw new UnsupportedOperationException("TUTK: not support operation");
    }
}
