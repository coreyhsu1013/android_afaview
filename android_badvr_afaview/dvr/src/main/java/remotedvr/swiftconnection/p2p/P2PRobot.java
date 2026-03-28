package remotedvr.swiftconnection.p2p;

import android.content.Context;
import android.util.Log;

import com.icatchinc.dvr.library.R;

import com.tutk.IOTC.IOTCAPIs;
import com.tutk.IOTC.P2PTunnelAPIs;


public class P2PRobot {
    private static final String TAG = "__P2PRobot__";

    private static final int MAX_CONNECTION = 256;
    public static final int DEFAULT_BUFFER_SIZE = 512000;

    private IP2PApi m_api = null;
    private int m_maxConnection = 256;
    private P2PApi m_type = P2PApi.TUTK;

    public static P2PRobot NewInstance( P2PApi api, int maxConnection, IP2PApi.TunnelStateChangeCallback callback) {
        switch (api) {
            case TUTK: {
                return new P2PRobot(new TutkP2PApi(callback), maxConnection, api);
            }
            case O2M: {
                return new P2PRobot(new O2mP2PApi(callback), maxConnection, api);
            }
        }
        return null;
    }

    public static P2PRobot NewInstance(Context context, P2PApi api, IP2PApi.TunnelStateChangeCallback callback) {
        switch (api) {
            case TUTK: {
                return new P2PRobot(new TutkP2PApi(callback), MAX_CONNECTION, api);
            }
            case O2M: {
                P2PRobot robot = new P2PRobot(new O2mP2PApi(callback), MAX_CONNECTION, api);
                robot.enableDebugLog(context.getResources().getInteger(R.integer.enableP2pDebugLog));
                return robot;
            }
        }
        return null;
    }

    private P2PRobot(IP2PApi api, int maxConnection, P2PApi type) {
        m_api = api;
        m_maxConnection = maxConnection;
        m_type = type;
    }

    private int m_init = -1;
    private int m_sid = -1;
    private String m_uid = null;
    private int m_portMappingIndex = -1;
    private int m_localPort = 10000;

    public boolean tunnelInit() {
        m_init = m_api.Initialize(m_maxConnection);
        Log.i(TAG, "tunnelInit: " + m_init);
        Log.e(TAG, "P2PTunnel_Version = " + m_api.GetVersion());
        return m_init > -1;
    }

    public boolean tunnelReinit() {
        if (m_init == P2PTunnelAPIs.TUNNEL_ER_ALREADY_INITIALIZED) {
            Log.i(TAG, "[tunnelReinit] =_=");
            tunnelDisconnenct();
//            int nConnectStop = m_api.ConnectStop (m_uid);
//            Log.i(TAG, "P2PTunnelAgent ConnectStop= " + nConnectStop);
//            int nDisconnectRet = m_api.Disconnect(m_sid);
//            Log.i(TAG, "P2PTunnelAgent Disconnect= " + nDisconnectRet);
//            m_api.DeInitialize();
//            m_init = m_api.Initialize(m_maxConnection); // only m_nMaxConn connection allowed
            tunnelDestroy();
            tunnelInit();



            Log.i(TAG, "P2PTunnelAgent re-init= " + m_init);
        }
        return  m_init > -1;
    }

    public void tunnelDestroy() {
        Log.d(TAG, "[tunnelDestroy]");
        if (m_init > -1) {
            m_api.DeInitialize();
        }
        m_init = m_api.Initialize(m_maxConnection);
        m_portMappingIndex = -1;
        m_uid = null;
        m_localPort++;
    }

    public void tunnelDeinit() {

    }

    public int tunnelConnect(String uid) {
        tunnelDisconnenct();

        m_uid = uid;

        byte[] baAuthData = m_api.getUserAuthorizedData();
        int[] pnErrFromDeviceCB = new int[1];

        m_sid = m_api.Connect(uid,
                baAuthData, baAuthData.length,
                pnErrFromDeviceCB);

        Log.i(TAG, "[tunnelConnect] sid= " + m_sid + ", err= " + pnErrFromDeviceCB[0]);
        return m_sid;
    }

    public int tunnelReconnect() {
        if(IOTCAPIs.IOTC_ER_SERVER_NOT_RESPONSE == m_sid) { //// ????
            Log.w(TAG, "[tunnelReconnect] re-init....");
            m_api.DeInitialize();
            m_init = m_api.Initialize(m_maxConnection);
        }
        Log.i(TAG, "[tunnelReconnect] " + m_init);
        m_sid = tunnelConnect(m_uid);
        return m_sid;
    }

    public void tunnelDisconnenct() {
        Log.d(TAG, "[tunnelDisconnenct]");
        if (m_portMappingIndex > -1) {
            m_api.StopPortMapping(m_portMappingIndex);
            m_portMappingIndex = -1;
        }

        if (m_sid > -1) {
            int nConnectStop = m_api.ConnectStop(m_uid);
            Log.i(TAG, "[tunnelDisconnenct] ConnectStop= " + nConnectStop);

            int nDisconnectRet = m_api.Disconnect(m_sid);
            Log.i(TAG, "[tunnelDisconnenct] Disconnect= " + nDisconnectRet);

            m_sid = -1;
        }
    }

    public void tunnelSetBufSize(int size) {
        m_api.SetBufSize(m_sid, size);
    }

    public int tunnelPortMapping(int localPort, int remotePort) {
        m_portMappingIndex = m_api.PortMapping(m_sid, localPort, remotePort);
        return m_portMappingIndex;
    }

    public int tunnelPortMapping(int remotePort) {
        m_portMappingIndex = m_api.PortMapping(m_sid, m_localPort, remotePort);
//        m_localPort = -1;
//        for (int i = remotePort ; i < remotePort + 32 ; i++)
//        {
//            int ret = m_api.PortMapping(m_sid, i, remotePort);
//            if (ret >= 0) {
//                m_portMappingIndex = ret;
//                m_localPort = i;
//                break;
//            }
//        }
        return m_portMappingIndex;
    }

    public void tunnelStopPortMapping() {
        m_api.StopPortMapping(m_portMappingIndex);
        m_portMappingIndex = -1;
    }

    public boolean isInitialized() {
        return m_init > -1;
    }

    public boolean isConnected() {
        return m_sid > -1;
    }

    public int getLocalPort() {
        return m_localPort;
    }

    public int getSid() {
        return m_sid;
    }

    public void enableDebugLog(int enable) {
        m_api.enableDebugLog(enable);
    }

    public P2PApi getType() {
        return m_type;
    }

    public int getHttpPort() {
        return m_api.getHTTPPort(m_sid);
    }
}
