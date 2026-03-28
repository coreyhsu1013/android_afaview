package remotedvr.swiftconnection.Native.PeerSDK.Type;


import remotedvr.swiftconnection.Native.NativeObject;

import java.util.Date;


/**
 * @brief Represents a range of time.
 */
public class TimeRange extends NativeObject {
	
	public static final String TAG = "__TimeRange__";
	
	protected native void nativeInit();
	protected native void nativeInit(TimeRange value);
	@Override
	protected native void nativeRelease();
	
	/**
	 * Initializes a new instance of the <b>TimeRange</b> class.
	 */
	
	public TimeRange() {
		
		super();
		nativeInit();
	}
	
	/**
	 * Initializes a new instance of the <b>TimeRange</b> class with specified <b>TimeRange</b> object.
	 * @param [in] value  The <b>TimeRange</b> instance.
	 */
	
	public TimeRange(TimeRange timeRange) {
		
		super();
		nativeInit(timeRange);
	}
	
	/**
	 * Initializes a new instance of the <b>TimeRange</b> class with specified <b>TimeRange</b> c-ptr.
	 * ONLY invoke in JNI layer.
	 * @param [in] value  The <b>TimeRange</b> instance.
	 */
	private native void nativeInit(long timeRange);
	private TimeRange(long timeRange) {
		
		super();
		nativeInit(timeRange);
	}

	/**
	 * @name Fields
	 */
	
	/**
	 * Gets the begin time in the <b>TimeRange</b>.
	 */
	public native Date getBegin();
	
	/**
	 * Gets the end time in the <b>TimeRange</b>.
	 */
	public native Date getEnd();
	
	
}
