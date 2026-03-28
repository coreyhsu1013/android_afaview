package remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args;


import remotedvr.swiftconnection.Native.NativeObject;

/**
 * @brief Contains state information and event data associated with a <b>ErrorOccurredEvent</b> event.
 */

public class ErrorOccurredEventArgs extends NativeObject {

	public static final String TAG = "__ErrorOccurredEventArgs__";

	protected boolean mResult;
	protected String  mMessage;
	public ErrorOccurredEventArgs(boolean result, String message) {
		
		mResult = result;
		mMessage = message;
	}

	@Override
	protected void nativeRelease() {
		// do nothing
	}

	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets the error.
	 */
	public boolean result() {
		
		return mResult;
	}

	public String message() {
		
		return mMessage;
	}
}
