package remotedvr.swiftconnection.Native.PeerSDK.Type;


import remotedvr.swiftconnection.Native.NativeObject;

/**
 * @brief Represents a time interval.
 */
public class TimeSpan extends NativeObject implements ITimeSpan {
	
	public static final String TAG = "__TimeSpane__";
	
	protected native void nativeInit();
	protected native void nativeInit(TimeSpan timeSpan);
	@Override
	protected native void nativeRelease();
	
	/**
	 * Initializes a new instance of the <b>TimeSpan</b> class.
	 */
	public TimeSpan() {

		super();
		nativeInit();
	}

	/**
	 * Initializes a new instance of the <b>TimeSpan</b> class with specified <b>TimeSpan</b> object.
	 * @param [in] value  The <b>TimeSpan</b> instance.
	 */
	public TimeSpan(TimeSpan timeSpan) {
		
		super();
		nativeInit(timeSpan);
	}
	
	/**
	 * Initializes a new instance of the <b>TimeSpan</b> class with specified <b>TimeSpan</b> c-ptr.
	 * ONLY invoke in JNI layer.
	 * @param [in] value  The <b>TimeSpan</b> instance.
	 */
	private native void nativeInit(long timeSpan);
	private TimeSpan(long timeSpan) {
		
		super();
		nativeInit(timeSpan);
	}


	/**
	 * @name Fields
	 */
	
	/**
	 * Gets the hours component of the time interval represented by the current <b>TimeSpan</b> structure.
	 */
	public native int getHours();
	
	/**
	 * Gets the minutes component of the time interval represented by the current <b>TimeSpan</b> structure.
	 */
	public native int getMinutes();
	
}
