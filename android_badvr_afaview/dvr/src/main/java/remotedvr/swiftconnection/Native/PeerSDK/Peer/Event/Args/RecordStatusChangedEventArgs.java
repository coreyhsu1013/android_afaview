package remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args;


import remotedvr.swiftconnection.Native.NativeObject;

/**
 * @brief Contains state information and event data associated with a <b>RecordStatusChangedEventArgs</b> event.
 */

public class RecordStatusChangedEventArgs extends NativeObject {

	public static final String TAG = "__RecordStatusChangedEventArgs__";
	
	protected  native void nativeInit();
	public RecordStatusChangedEventArgs() {
		
		super();
		nativeInit();
	}

	@Override
	protected native void nativeRelease();

	
	/**
	 * TODO ?
	 */
	// RecordStatusChangedEventArgs(_R const& e);
	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets id of changed channel.
	 */
	public native int getChannel();
}
