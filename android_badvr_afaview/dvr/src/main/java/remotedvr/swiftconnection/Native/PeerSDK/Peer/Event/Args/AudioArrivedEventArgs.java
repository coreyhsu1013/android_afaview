package remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args;


import remotedvr.swiftconnection.Native.NativeObject;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;

/**
 * @brief Contains state information and event data associated with a <b>AudioArrivedEvent</b> event.
 */

public class AudioArrivedEventArgs extends NativeObject {

	public AudioArrivedEventArgs() {

	}

	@Override
	protected native void nativeRelease();

	
	/**
	 * TODO ?
	 */
	// AudioArrivedEventArgs(_R const& e);
	
	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets type of audio samples.
	 */
	public native int getType();
	
	/**
	 * Gets channel id of audio samples.
	 */
	public native int getChannel();
	
	/**
	 * Gets length of audio samples.
	 */
	public native int getBufferLength();

	/**
	 * Gets a pointer to a buffer containing audio samples.
	 */
	public native byte[] getBuffer();
	
	/**
	 * Gets PTS of audio samples.
	 */
	public native long getPTS();
	
	/**
	 * Gets time of audio samples
	 */
	public native DateTime getTime();
}
