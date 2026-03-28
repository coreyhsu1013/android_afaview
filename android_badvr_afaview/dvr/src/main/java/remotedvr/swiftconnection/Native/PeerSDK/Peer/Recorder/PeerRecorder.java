package remotedvr.swiftconnection.Native.PeerSDK.Peer.Recorder;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;

public class PeerRecorder extends NativeBaseObject {
	
	public static final String TAG = "__PeerRecorder__";

	protected native void nativeInit(long peer);
	@Override
	protected native void nativeRelease();
	
	public PeerRecorder(Peer peer) {
		
		super();
		nativeInit(peer.getNativeAddress());
	}

	public PeerRecorder(long peer) {
		
		super();
		nativeInit(peer);
	}

	/*
	protected void finalize() throws Throwable {
		
		super.finalize();
		nativeRelease();
	}
	*/
	/**
	 * @name Fields
	 */
	
	/**
	 * Get the recording status of every channel.
	 */
	public native int[] getRecordStatus();
}
