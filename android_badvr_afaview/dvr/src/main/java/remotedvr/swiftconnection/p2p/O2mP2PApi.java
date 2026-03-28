package remotedvr.swiftconnection.p2p;

import android.util.Log;

import com.p2p.pppp_api.PPPP_APIs;
import com.p2p.pppp_api.st_User_Profile;
import com.tutk.IOTC.sP2PTunnelSessionInfo;


public class O2mP2PApi extends IP2PApi implements PPPP_APIs.IP2PTunnelCallback {
    final static String TAG = "__O2mP2PApi__";

    private PPPP_APIs m_api;

    O2mP2PApi(IP2PApi.TunnelStateChangeCallback callback) {
        super(callback);
        Log.d(TAG, "[O2mP2PApi] @__@");
        m_api = new PPPP_APIs(this);
    }

    ///////////////////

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
        return PPPP_APIs.P2PTunnel_Version();
    }

    byte[] getUserAuthorizedData() {
        return "".getBytes();
    }

    ////////////////////

    public P2PApi api() {
        return P2PApi.O2M;
    }

    @Override
    public void onTunnelStatusChanged(int nErrCode, int nSID) {
        if (m_callback != null)
            m_callback.onTunnelStatusChanged(nErrCode, nSID);
    }

    @Override
    public int onTunnelSessionInfoChanged(sP2PTunnelSessionInfo object) {
        if (m_callback != null) {
            m_callback.onTunnelSessionInfoChanged(object);
            return 0;
        }
        return -1;
    }

    @Override
    public void enableDebugLog(int enable) {
        m_api.P2PTunnel_ShowDebug(enable);
    }

    @Override
    public int getHTTPPort(int sid) {
        st_User_Profile stUserProfile = new st_User_Profile();
        int ret = m_api.P2PTunnelAgent_GetProfile(sid, stUserProfile);
        Log.d(TAG, "[getHttpPort] http[" + stUserProfile.HttpPort + "], result=>" + ret);
        return stUserProfile.HttpPort;
    }
 }
