package remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args;


import remotedvr.swiftconnection.Native.NativeObject;

/**
 * @brief Contains state information and event data associated with a <b>ProgressChangedEvent</b> event.
 */

public class ProgressChangedEventArgs extends NativeObject {

	protected int mProgress;

	public ProgressChangedEventArgs(int progress) {
		
	    mProgress = progress;
	}

	@Override
	protected native void nativeRelease();

	
	/**
	 * TODO ?
	 */
	// ProgressChangedEventArgs(_R const& e);
	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets the progress percentage.
	 */
	public int getPercentage() {
	    
	    return mProgress;
	}
}
