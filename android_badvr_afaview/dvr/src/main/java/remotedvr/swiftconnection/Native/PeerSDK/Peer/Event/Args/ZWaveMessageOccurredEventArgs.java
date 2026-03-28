package remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args;


import remotedvr.swiftconnection.Native.NativeObject;

/**
 * @brief Contains state information and event data associated with a <b>VideoLossChangedEvent</b> event.
 */
public class ZWaveMessageOccurredEventArgs extends NativeObject {

	public static final String TAG = "_ZWaveMessageEventArgs__";

	protected int m_nScenarioType;
	protected int m_nNodeID;
	protected int m_nAlarm;
	protected int m_nSwitch;
	protected int m_nTamper;
	protected int m_nTemperature;
	
	public ZWaveMessageOccurredEventArgs(int nScenarioType, int nNodeID, int nAlarm, int nSwitch, int nTamper, int nTemperature) {
		m_nScenarioType = nScenarioType;
		m_nNodeID = nNodeID;
		m_nAlarm = nAlarm;
		m_nSwitch = nSwitch;
		m_nTamper = nTamper;
		m_nTemperature = nTemperature;
	}
	
	@Override
	protected void nativeRelease() {
		// do nothing
	}
	
	/**
	 * @name Fields
	 */
	

	/**
	 * Gets all status
	 */
//	public int[] GetAllStatus() {
//		
//		return m_nAllStatus;
//	}
//	
//	/**
//	 * Get corresponding node ID
//	 */
	public int getScenarioType() {
		return m_nScenarioType;
	}

	public int getNodeID() {
		return m_nNodeID;
	}

	public int getAlarm() {
		return m_nAlarm;
	}

	public int getSwitch() {
		return m_nSwitch;
	}

	public int getTamper() {
		return m_nTamper;
	}

	public int getTemperature() {
		return m_nTemperature;
	}
//	
//	/**
//	 * Get corresponding status
//	 */
//	public int getStatus() {
//		return m_nAllStatus[1];
//	}
//
//	/**
//	 * Get corresponding mode
//	 */
//	public int getMode() {
//		return m_nAllStatus[2];
//	}
	

}
