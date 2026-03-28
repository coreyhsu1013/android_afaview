package remotedvr.swiftconnection.Native.PeerSDK.Peer.Channel;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;

public class PeerAudio extends NativeBaseObject {
	
	public static final String TAG = "__PeerAudio__";

	protected native void nativeInit(long peer, int index);
	
	/**
	 * Constructor
	 * @param [in] peer      Peer object
	 * @param [in] index     the index of the channel
	 * @return 
	 */
	public PeerAudio(Peer peer, int index) {
		
		super();
		nativeInit(peer.getNativeAddress(), index);
	}
	
	/**
	 * Constructor 
	 * @param [in] peer      the native address of peer pointer within Peer object
	 * @param [in] index     the index of the channel
	 * @return 
	 */
	public PeerAudio(long peer, int index) {
		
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
	 * @name Fields
	 */
	
	/**
	 * Gets a value that indicates whether the audio is present.
	 */
	public native boolean isPresent();
}
