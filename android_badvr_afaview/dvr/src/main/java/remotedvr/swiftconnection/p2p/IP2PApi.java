package remotedvr.swiftconnection.p2p;


import com.tutk.IOTC.sP2PTunnelSessionInfo;

/**
 * Created by -_____- on 2018/3/3.
 */

abstract public class IP2PApi {

    protected TunnelStateChangeCallback m_callback;

    IP2PApi(TunnelStateChangeCallback callback) {
        m_callback = callback;
    }



    abstract int  Initialize(int maxConnectionAllowed); // only support one sesseion connection
    abstract void DeInitialize();
    abstract int  Connect(String UID, byte[] authData, int authDataLength, int[] errFromDeviceCB);
    abstract int  ConnectStop(String UID);
    abstract int  Disconnect(int SID);
    abstract int  PortMapping(int SID, int localPort, int remotePort);
    abstract void StopPortMapping(int index);
    abstract int  StopPortMapping_byIndexArray(int[] indexArray, int indexNum);
    abstract int  SetBufSize(int SID, int size);
    abstract int  GetVersion();

    abstract byte[] getUserAuthorizedData();

    abstract public P2PApi api();

    protected P2PConnectState m_state = P2PConnectState.NONE;

    public P2PConnectState getConnectState() {
        return m_state;
    }

    synchronized public void setConnectState(P2PConnectState state) {
        m_state = state;
    }

    public void enableDebugLog(int enable) {
    }

    abstract int getHTTPPort(int nSID);

    public interface TunnelStateChangeCallback {
        void onTunnelStatusChanged(int nErrCode, int nSID);
        void onTunnelSessionInfoChanged(sP2PTunnelSessionInfo object);
    }
}
