package remotedvr.swiftconnection.Native.PeerSDK.Peer;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Channel.PeerChannel;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.HDDList.PeerHDD;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.IO.PeerRelay;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.LogList.PeerLog;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.RecordList.PeerRecordList;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Recorder.PeerRecorder;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Scheduler.PeerScheduler;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Stream.PeerStream;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;
import remotedvr.swiftconnection.dvr.DeviceType;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.IO.PeerPTZ;

public class Peer extends NativeBaseObject {
	public interface PeerInterface {
		void ReceiveRetryConnectCount(int retryCount);
	}
	
	public static final String TAG = "__Peer__";

	public int connectStatus = ConnectStatus.None;
	public class ConnectStatus {
	    public final static int None         = 0xa;
	    public final static int Connecting   = 0xb;
	    public final static int Connected    = 0xc;
	    public final static int Disconnected = 0xd;
	}

	private PeerInterface mPeerInterface = null;

	protected  native  void nativeInit(int sType);
	@Override
	protected native void nativeRelease();

	public native void Reboot();

	public Peer() {
        this(DeviceType.DVR.getId());
    }

    public Peer(int nMethod) {
        super();
		nativeInit(nMethod);
	}

	/**
	 * Must be called manually.
	 */
	public void release() {
		nativeRelease();
	}
	

	//Andi109- Onvif
	//public native boolean       connect(String host, int port, String user, String password, String type, boolean tryOthers);

	/*Andi109+ S Onvif*/
	public boolean      		connect(String host, int port, String user, String password, String type, boolean tryOthers, String oem, boolean isSupportedCapital){
		if(type.equals("Maya_Mobile")){
			return connectDVR(host, port, user, password, type, tryOthers, oem, isSupportedCapital);
		}
		else{
			return connectOnvif(host, port, user, password, type, tryOthers);
		}
	}
	
	public native boolean       connectDVR(String host, int port, String user, String password, String type, boolean tryOthers, String oem, boolean isSupportedCapital);
	public native boolean       connectOnvif(String host, int port, String user, String password, String type, boolean tryOthers);
	/*Andi109+ E Onvif*/
	
	public native boolean       createLiveStream(boolean isSupportedCapital,PeerStream result);
	public native boolean       createRecordedStream(boolean isSupportedCapital,DateTime start, PeerStream result);
	public native boolean       createRecordedStream(boolean isSupportedCapital,DateTime start, DateTime end, PeerStream result);
	public native void          createRecordList(PeerRecordList result);
	public native PeerLog[]     getLogList();
	public native PeerHDD[]     getHDDList();
	public native void          ack();
	public native boolean       isAvailableVideoFormatDetection(int detection);
	public native void          setVideoFormatDetectMethod(int detection);
	
	public native boolean       isSupportedDeviceUUID();
	public native boolean       isSupportedPushNotification();
	public native boolean       isSupportedVirtualControl();
	public native boolean       isSupportedNotificationScheduling();
	public native boolean       isSupportedSchedulingEventType(int type);
	public native boolean 		isRelaySupported();
	public native boolean       isSupportedAdvancedRelayControl();

	//andi040- add name for notification
	//public native boolean       registerPushNotification(String token);
	//andi040+ add name for notification
    public native boolean registerPushNotification(String token, String name);

    public native boolean unregisterPushNotification(String token);

    public native boolean isPushNotificationRegistered(String token);

    public native boolean hasPermission(int permission);

    public static native void   startup();
	public static native void   cleanup();
	
	public native String        Type();
	
	
	public native int           getVideoFormatDetectMethod();
	public native int           getOutputVideoFormat();
	public native String        getVersion();
	public native String        getDeviceUUID();
	
	public native PeerChannel[] getChannels();
	public native PeerRelay[]   getRelays();
	public native PeerRecorder getRecorder();
	public native PeerScheduler getScheduler();

	public native int getRelayMode(int index);
	public native int getRelayContinueTime(int index);
	public native boolean setRelayMode(int index, int relayMode, int continueTime);
	public native boolean setManualRelayDuration(int index, int duration);
	public native void resetSystemConfiguration();

	//Andi115+ Onvif PTZ
	public native PeerPTZ getPTZ();

	
	public native void twowayInit(String address, int port,String user, String pass);	
	public native boolean twowayBegin();	
	public native boolean twowaySendbuffer(byte[] buffer, int size);
	public native void twowayReceivebuffer(byte[] buffer, int size);
	public native void twowayEnd();
	public native boolean twowayIsstop();
	public native void ADPCMEncoderInit(int channel, int bitdepth, int samplerate);
	//andi045- solve crash in nexus 7
	//public native void ADPCMEncoderProcess(byte[] input, int isize, byte[] output, int osize);
	//andi045+ solve crash in nexus 7
	public native void ADPCMEncoderProcess(short[] input, int isize, byte[] output, int osize);
	
	public String save_peer_host;
	public String save_peer_user;
	public String save_peer_pass;
	public int	  save_peer_port;
	/**
	 * Event
	 */
	@Override
	protected native void addVideoLossChangedListener(int mId, VideoLossChangedListener l);
	
	@Override
	protected native void addVideoMotionChangedListener(int mId, VideoMotionChangedListener l);
	
	@Override
	protected native void addErrorOccurredListener(int mId, ErrorOccurredListener l);

	public void setPeerInterface(PeerInterface mPeerInterface) {
		this.mPeerInterface = mPeerInterface;
	}

	public void ReceiveRetryConnectCount(int retryCount)
	{
		if (this.mPeerInterface != null)
		{
			this.mPeerInterface.ReceiveRetryConnectCount(retryCount);
		}
	}
}
