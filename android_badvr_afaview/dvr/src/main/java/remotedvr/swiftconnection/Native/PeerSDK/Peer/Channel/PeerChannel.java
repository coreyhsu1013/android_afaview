package remotedvr.swiftconnection.Native.PeerSDK.Peer.Channel;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;

public class PeerChannel extends NativeBaseObject {

	public static final String TAG ="__PeerChannel__";
	
	protected native void nativeInit(Peer peer, int index);
	@Override
	public native void nativeRelease();

	public PeerChannel(Peer peer, int index) {
		
		super();
		nativeInit(peer, index);
	}

	protected void finalize() throws Throwable {
		
		super.finalize();
		nativeRelease();
	}

	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets the channel index.
	 */
	public native int getIndex();
	
	/**
	 * Gets the channel name.
	 */
	public native String getName();
	
	/**
	 * Gets the associated video.
	 */
	public native PeerVideo getVideo();
	
	/**
	 * Gets the associated audio.
	 */
	public native PeerAudio getAudio();

}
