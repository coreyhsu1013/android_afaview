package remotedvr.swiftconnection.Native.PeerSDK.Peer.IO;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;

public class PeerPTZ extends NativeBaseObject {
	
	public static final String TAG = "__PeerPTZ__";

	public boolean mIsMoving = false;
	public int mMovingCount = 0;

	protected native void nativeInit(Peer peer, int index);
	public PeerPTZ(Peer peer, int index) {
		
		super();
		nativeInit(peer, index);
	}
	
	/**
	 * invoke in JNI layer
	 */
	private native void nativeInit(long peer, int index);
	private PeerPTZ(long peer, int index) {
		
		super();
		nativeInit(peer, index);
	}

	/*Andi115+ S Onvif PTZ*/
	public native void nativeInit(long peer);
	public PeerPTZ(long peer) {
		
		super();
		nativeInit(peer);
	}
	/*Andi115+ E Onvif PTZ*/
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
	 * Stop PTZ operation.
	 * @return  A value that represents the error.
	 */
	public native int stop();
	
	/**
	 * Move/Rotate PTZ.
	 * @param [in] x     X-axis (-1.0 through 1.0).
	 * @param [in] y     Y-axis (-1.0 through 1.0).
	 * @param [in] stop  Send stop after send move command.
	 * @return  A value that represents the error.
	 */
	public native int move(double x, double y, boolean stop);
	
	/**
	 * Zoom.
	 * @param [in] speed  Zoom speed. (-1.0 through 1.0).
	 * @param [in] stop   Send stop after send move command.
	 * @return  A value that represents the error.
	 */
	public native int doZoom(double speed, boolean stop);
	
	/**
	 * Focus.
	 * @param [in] speed  Focus speed. (-1.0 through 1.0).
	 * @param [in] stop   Send stop after send move command.
	 * @return  A value that represents the error.
	 */
	public native int doFocus(double speed, boolean stop);
	
	/**
	 * Adjust IRIS.
	 * @param [in] speed  IRIS open/close speed. (-1.0 through 1.0).
	 * @param [in] stop   Send stop after send move command.
	 * @return  A value that represents the error.
	 */
	public native int doIris(double speed, boolean stop);
	
	/**
	 * Auto adjust focus.
	 * @return  A value that represents the error.
	 */
	public native int doAutoFocus();
	
	/**
	 * Auto adjust IRIS.
	 * @return  A value that represents the error.
	 */
	public native int doAutoIris();
	
	/**
	 * Set a preset point.
	 * @param [in] preset  present number.
	 * @return  A value that represents the error.
	 */
	public native int setPreset(int preset);
	
	/**
	 * Go to a preset point.
	 * @param [in] preset  present number.
	 * @return  A value that represents the error.
	 */
	public native int goPreset(int preset);
	
	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets a value that indicates whether the PTZ support zoom capacity.
	 */
	public native boolean canZoom();
	
	/**
	 * Gets a value that indicates whether the PTZ support focus capacity.
	 */
	public native boolean canFocus();
	
	/**
	 * Gets a value that indicates whether the PTZ support IRIS capacity.
	 */
	public native boolean canIris();
	
	/**
	 * Gets a value that indicates whether the PTZ support auto focus capacity.
	 */
	public native boolean canAutoFocus();
	
	/**
	 * Gets a value that indicates whether the PTZ support auto IRIS capacity.
	 */
	public native boolean canAutoIris();
	
	
	/**
	 * Gets a value that indicates whether the PTZ support go/set preset capacity.
	 */
	public native boolean canPreset();
	
	
	/**
	 * Gets a list that indicates whether the PTZ's available preset points.
	 */
	
	public native int[] getAvailablePreset();
	
	/**
	 * Gets a value that indicates whether the PTZ is enabled or not.
	 */
	public native boolean getEnabled();
	
}
