package remotedvr.swiftconnection.Native.PeerSDK.Peer.IO;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;

public class PeerRelay extends NativeBaseObject {
	
	public static final String TAG = "__PeerRelay__";

	private native void nativeInit(long peer, int index);
	
	public PeerRelay(Peer peer, int index) {
		
		super();
		nativeInit(peer.getNativeAddress(), index);
	}
	
	public PeerRelay(long peer, int index) {
		
		super();
		nativeInit(peer, index);
	}

	@Override
	protected native void nativeRelease();

	protected void finalize() throws Throwable {
		
		super.finalize();
		nativeRelease();
	}


	/**
	 * @name Methods
	 */
	
	/**
	 * Turn on relay in seconds.
	 * @param [in]  seconds  Seconds.
	 * @return  A value that represents the error.
	 */
	public native boolean activate(int seconds);
	
	/**
	 * Change the relay pole.
	 * @param [in]  pole  Relay pole.
	 * @return  A value that represents the error.
	 */
	public native boolean doSwitch(int pole);
	
	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets current relay pole.
	 */
	public native int getPole();
}
