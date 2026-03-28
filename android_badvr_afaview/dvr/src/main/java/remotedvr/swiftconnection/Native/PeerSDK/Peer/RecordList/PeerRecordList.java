package remotedvr.swiftconnection.Native.PeerSDK.Peer.RecordList;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Type.TimeRange;
import remotedvr.swiftconnection.Native.PeerSDK.Type.TimeSpan;

public class PeerRecordList extends NativeBaseObject {

	public static final String TAG = "__PeerRecordList__";

	protected native void nativeInit();
	@Override
	protected native void nativeRelease();
	
	public PeerRecordList() {
		
		super();
		nativeInit();
	}
	
	/**
	 * Must be called manually.
	 */
	public void release() {
		
		nativeRelease();
	}
	


	/**
	 * TODO:
	 * @private
	 */
	// PeerResult Initialize(_R* peer);
	
	
	/**
	 * @name Methods
	 */
	
	/**
	 * Get days in the month which has any recording segment.
	 * @param [in] year     The year (1970 through 2038).
	 * @param [in] month    The month (1 through 12).
	 * @param [out] result  The days has any recording segment.
	 * @return  A value that represents the error.
	 */
	public native int[] getRecordedDaysOfMonth(int year, int month);
	
	/**
	 * Get minutes in the date which has recording segment.
	 * @param [in] year     The year (1970 through 2038).
	 * @param [in] month    The month (1 through 12).
	 * @param [in] day      The day (1 through the number of days in <i>month</i>.
	 * @param [out] result  The minutes has recording segment.
	 * @return  A value that represents the error.
	 */
	public native TimeSpan[] getRecordedMinutesOfDay(int year, int month, int day);
	
	/**
	 * Get all recording segments.
	 * @param [out] result  The segment list.
	 * @return  A value that represents the error.
	 */
	public native TimeRange[] getList();
	
	/**
	 * Delete the <b>PeerRecordList</b> instance.
	 * ONLY invoke in JNI layer.
	 * @return  A value that represents the error.
	 */
	private native boolean dispose() ;
}
