package remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args;


import remotedvr.swiftconnection.Native.NativeObject;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;

/**
 * @brief Contains state information and event data associated with a <b>VideoArrivedEvent</b> event.
 */

public class VideoArrivedEventArgs extends NativeObject {

	public VideoArrivedEventArgs() {
	}

	@Override
	protected native void nativeRelease();

	
	/**
	 * TODO ?
	 */
	// VideoArrivedEventArgs(_R const& e);
	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets type of video frame.
	 */
	public native int getType();
	
	/**
	 * Gets channel id of video frame.
	 */
	public native int getChannel();

	/**
	 * Gets length of video frame
	 */
	public native int getBufferLength();
	
	/**
	 * Gets a pointer to a buffer containing video frame.
	 */
	public native byte[] getBuffer();
	
	/**
	 * Gets PTS of video frame.
	 */
	public native long getPTS();
	
	/**
	 * Gets time of video frame.
	 */
	public native DateTime getTime();
	
	/**
	 * Gets width of video image.
	 */
	public native int getWidth();
	
	/**
	 * Gets height of video image.
	 */
	public native int getHeight();
	
}
