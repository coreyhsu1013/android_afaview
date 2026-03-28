package remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args;


import remotedvr.swiftconnection.Native.NativeObject;

/**
 * @brief Contains state information and event data associated with a <b>CompletedEvent</b> event.
 */

public class CompletedEventArgs extends NativeObject {

	protected boolean mTerminated = false;

	public CompletedEventArgs(boolean terminated) {

	    mTerminated = terminated;
	}

	@Override
	protected native void nativeRelease();

	/**
	 * TODO ?
	 */
	// CompletedEventArgs(_R const& e);
	
	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets a value that indicates the action is terminated by user.
	 */
	public native boolean isTerminated();

}
