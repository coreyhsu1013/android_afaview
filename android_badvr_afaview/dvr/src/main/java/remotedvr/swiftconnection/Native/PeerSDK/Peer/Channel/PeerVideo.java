package remotedvr.swiftconnection.Native.PeerSDK.Peer.Channel;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.IO.PeerPTZ;

public class PeerVideo extends NativeBaseObject {
	
	public static final String TAG = "__PeerVideo__";
	
	protected native void nativeInit (long peer, int index);
	
	/**
	 * Constructor
	 * @param [in] peer      Peer object
	 * @param [in] index     the index of the channel
	 * @return 
	 */
	public PeerVideo(Peer peer, int index) {
		
		super();
		nativeInit(peer.getNativeAddress(), index);
	}
	
	/**
	 * Constructor
	 * @param [in] peer      the native address of peer pointer within Peer object
	 * @param [in] index     the index of the channel
	 * @return 
	 */
	public PeerVideo(long peer, int index) {

		super();
		nativeInit(peer, index);
	}

	protected void finalize() throws Throwable {
		
		super.finalize();
		nativeRelease();
	}

	@Override
	protected native void nativeRelease();

	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets the associated PTZ.
	 */
	public native PeerPTZ getPTZ();
	
	/**
	 * Check video is loss or not.
	 */
	public native boolean isLoss();
	
	/**
	 * Check video is motion or not.
	 */
	public native boolean isMotion();
	
	/**
	 * Get source video format.
	 */
	public native int getFormat();
}
