package remotedvr.swiftconnection.Native.PeerSDK.Peer.HDDList;


import remotedvr.swiftconnection.Native.NativeBaseObject;

public class PeerHDD extends NativeBaseObject {
	
	public static final String TAG = "__PeerHDD__";

	@Override
	protected native void nativeRelease();
	
	protected  native void nativeInit();
	public PeerHDD() {
		nativeInit();
	}
	
	protected native void nativeInit(PeerHDD hdd);
	public PeerHDD(PeerHDD hdd) {
		
		super();
		nativeInit(hdd);
	}

	private native void nativeInit(long hdd);
	private PeerHDD(long hdd) {
		
		super();
		nativeInit(hdd);
	}

	/**
	 * @name Fields
	 */
	
	/**
	 * Gets total capacity of the HDD.
	 */
	public native long getCapacity();
	
	/**
	 * Gets available capacity of the HDD.
	 */
	public native long getAvailable();
}
