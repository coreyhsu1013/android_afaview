package remotedvr.swiftconnection.Native.PeerSDK.Type;


import remotedvr.swiftconnection.Native.NativeObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;

public class DateTime extends NativeObject {
	
	public static final String TAG = "__DateTime__";

	/**
	 * Initializes a new instance of the <b>DateTime</b> class.
	 */
	protected native void nativeInit();
	public DateTime() {
		
		super();
		nativeInit();
	}
	
	protected native void nativeInit(DateTime datetime);
	public DateTime(DateTime datetime) {
		
		super();
		nativeInit(datetime);
	}

	/**
	 * Initializes a new instance of the <b>DateTime</b> class.
	 * ONLY invoke in JNI layer
	 */
	private native void nativeInit(long datetime);
	private DateTime (long datetime)
	{
		super();
		nativeInit(datetime);
	}
	
	private native void nativeInit(long dateTime, boolean isSDK);
	private DateTime (long datetime, boolean isSDK)
	{
		super();
		nativeInit(datetime, true);
	}

	/**
	 * Initializes a new instance of the <b>DateTime</b> class to the specified year, month, and day for the specified <b>Peer</b>.
	 * @param [in] year   The year (1970 through 2038).
	 * @param [in] month  The month (1 through 12).
	 * @param [in] day    The day (1 through the number of days in <i>month</i>.
	 * @param [in] peer   The <b>Peer</b> instance.
	 */
	protected native void nativeInit(int year, int month, int day, Peer peer);
	public DateTime(int year, int month, int day, Peer peer) {
		
		super();
		nativeInit(year, month, day, peer);
	}
	
	/**
	 * Initializes a new instance of the <b>DateTime</b> class to the specified year, month, day, hour, minute, and second for the specified <b>Peer</b>.
	 * @param [in] year    The year (1970 through 2038).
	 * @param [in] month   The month (1 through 12).
	 * @param [in] day     The day (1 through the number of days in <i>month</i>.
	 * @param [in] hour    The hours (0 through 23).
	 * @param [in] minute  The minutes (0 through 59).
	 * @param [in] second  The second (0 through 59).
	 * @param [in] peer    The <b>Peer</b> instance.
	 */
	protected native void nativeInit(int year, int month, int day, int hour, int minute, int second, Peer peer);
	public DateTime(int year, int month, int day, int hour, int minute, int second, Peer peer) {
		
		super();
		nativeInit(year, month, day, hour, minute, second, peer);
	}

	/**
	 * Initializes a new instance of the <b>DateTime</b> class to the specified year, month, and day for the specified <b>Peer</b>.
	 * @param [in] year   The year (1970 through 2038).
	 * @param [in] month  The month (1 through 12).
	 * @param [in] day    The day (1 through the number of days in <i>month</i>.
	 * @param [in] hour    The hours (0 through 23).
	 * @param [in] minute  The minutes (0 through 59).
	 * @param [in] second  The second (0 through 59).
	 * @param [boolean] withDaylightSavingTime Is need with DaylightSavingTime.
	 * @param [in] peer   The <b>Peer</b> instance.
	 */
	protected native void nativeInit(int year, int month, int day, int hour, int minute, int second, boolean withDaylightSavingTime, Peer peer);
	public DateTime(int year, int month, int day, int hour, int minute, int second, boolean withDaylightSavingTime, Peer peer) {
		super();
		nativeInit(year, month, day, hour, minute, second, withDaylightSavingTime, peer);
	}

	/**
	 * Returns a new <b>DateTime</b> object that is set to a given number of seconds.
	 * @param [in]  seconds  Seconds.
	 * @return  A new <b>DateTime</b> object that is set to seconds seconds.
	 */
	protected native void  nativeInit(DateTime src, int seconds);
	protected DateTime(DateTime src, int seconds) {
		
		super();
		nativeInit(src, seconds);
	}
	public DateTime add(int secornds) {

		return new DateTime(this, secornds);
	}

	@Override
	protected native void nativeRelease();
	

	protected void finalize() throws Throwable {
		
		super.finalize();
		nativeRelease();
	}
	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets the time difference between the current time zone's standard time and UTC.
	 */
	public native long getTime();
	

	/**
	 * Gets difference in seconds between local time and UTC.
	 */
	public native long getTZ();
	
	/**
	 * Gets the bias in the number of seconds that daylight time for the specified time zone differs from UTC.
	 */
	public native long getDST();
	
	/**
	 * Gets the year component of the date represented by this instance.
	 */
	public native int getYear();
	
	/**
	 * Gets the month component of the date represented by this instance.
	 */
	public native int getMonth();
	
	/**
	 * Gets the day of the month represented by this instance.
	 */
	public native int getDay();
	
	/**
	 * Gets the minute component of the hour represented by this instance.
	 */
	public native int getHour();
	
	/**
	 * Gets the minute component of the date represented by this instance.
	 */
	public native int getMinute();
	
	/**
	 * Gets the seconds component of the date represented by this instance.
	 */
	public native int getSecond();
	
	/**
	 * Gets the day of the week represented by this instance.
	 */
	public native int getWeekday();
}
