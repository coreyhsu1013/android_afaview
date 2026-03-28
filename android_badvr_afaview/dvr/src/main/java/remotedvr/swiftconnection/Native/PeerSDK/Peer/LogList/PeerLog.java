package remotedvr.swiftconnection.Native.PeerSDK.Peer.LogList;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;

public class PeerLog extends NativeBaseObject {
	
	public static final String TAG = "__PeerLog__";

	protected native void nativeInit();
	public PeerLog() {
		nativeInit();
	}
	
	protected native void nativeInit(PeerLog log);
	public PeerLog(PeerLog log) {
		nativeInit(log);
	}

	private native void nativeInit(long log);
	private PeerLog(long log) {
		
		super();
		nativeInit(log);
	}

	@Override
	protected native void nativeRelease();

	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets time of the log.
	 */
	public native DateTime getTime();
	
	/**
	 * Gets type of the log.
	 */
	public native int getType();
	
	/**
	 * Gets a value that indicates whether the time has recording segment.
	 */
	public native boolean isPlayable();
	
	/**
	 * Gets a value that indicates whether the <i>Channel</i> field has value.
	 */
	public native boolean hasChannel();
	
	/**
	 * Gets channel value.
	 */
	public native int getChannel();
}
