package remotedvr.swiftconnection.Native.PeerSDK.Peer.LogList.Type;

import android.content.Context;

import com.icatchinc.dvr.library.R;


/**
 * @brief Specifies type of system log.
 */
public class LogType {

	/**
	 * Indicates a power on event.
	 */
	public static final int LogType_PowerOn = 0;

	/**
	 * Indicates a channel recording event.
	 */
	public static final int LogType_RecordCH = 1;

	/**
	 * Indicates a videoloss event.
	 */
	public static final int LogType_VLoss = 2;

	/**
	 * Indicates a sensor triggerred event.
	 */
	public static final int LogType_Sensor = 3;

	/**
	 * Indicates a video motion event.
	 */
	public static final int LogType_Motion = 4;

	/**
	 * Indicates a user login event.
	 */
	public static final int LogType_Login = 5;

	/**
	 * Indicates a user logout event.
	 */
	public static final int LogType_Logout = 6;

	/**
	 * Indicates a event that user exports or downloads system configuration.
	 */
	public static final int LogType_ConfigExport = 7;

	/**
	 * Indicates a event that user restores system configuration.
	 */
	public static final int LogType_ConfigDefault = 8;

	/**
	 * Indicates a event that user imports another system configuration.
	 */
	public static final int LogType_ConfigImport = 9;

	/**
	 * Indicates a event that user exports system log.
	 */
	public static final int LogType_LogExport = 10;

	/**
	 * Indicates a event that user erases all system logs.
	 */
	public static final int LogType_LogClear = 11;

	/**
	 * Indicates a event that user changes system (peer) time.
	 */
	public static final int LogType_ChangeDateTime = 12;

	/**
	 * Indicates a event that user changes recording configuration.
	 */
	public static final int LogType_ChangeRecordSetting = 13;

	/**
	 * Indicates a event that user formats HDDs.
	 */
	public static final int LogType_HDDFormat = 14;

	/**
	 * Indicates a event that user changes HDD flags.
	 */
	public static final int LogType_HDDSet = 15;

	/**
	 * Indicates a event that user upgrade firmware.
	 */
	public static final int LogType_Upgrade = 16;

	/**
	 * Indicates a event that user perform a backup job.
	 */
	public static final int LogType_Backup = 17;

	/**
	 * Indicates a event that administrator password has changed.
	 */
	public static final int LogType_ChangeAdminPass = 18;

	/**
	 * Indicates no HDD in system event.
	 */
	public static final int LogType_NoHDD = 19;

	/**
	 * Indicates all HDDs are full.
	 */
	public static final int LogType_HDDFull = 20;

	/**
	 * Indicates a HDD error event.
	 */
	public static final int LogType_HDDError = 21;

	/**
	 * Indicates a MCU error event.
	 */
	public static final int LogType_MCUError = 22;

	/**
	 * Indicates a system error event.
	 */
	public static final int LogType_SystemError = 23;

	/**
	 * Indicates a event that system failed to write HDD.
	 */
	public static final int LogType_WriteError = 24;

	/**
	 * Indicates a event that system reboots.
	 */
	public static final int LogType_Reboot = 25;
	
	/**
	 * Indicates a video loss event.
	 */
	public static final int LogType_VLossStop = 26;
	
	/**
	 * Indicates a sensor stop event.
	 */
	public static final int LogType_SensorStop = 27;
	
	/**
	 * Indicates a motion stop event.
	 */
	public static final int LogType_MotionStop = 28;
	
	/**
	 * Indicates a Power off event.
	 */
	public static final int LogType_PowerOff = 29;

	/*Andi+ S New log type*/
    /**
     * Indicates a login dvr
     */
	public static final int LogType_II = 30;
    
    /**
     * Indicates a log out dvr
     */
	public static final int LogType_IO = 31;
    
    /**
     * Indicates an "aware line" detection
     */
	public static final int LogType_LR = 32;
    
    /**
     * Indicates a area detection
     */
    public static final int LogType_FR = 33;
    
    /**
     * Indicates a people counting
     */
    public static final int LogType_PP = 34;
	/*Andi+ E New log type*/
    
	public static String tostring(Context context, int type) {
		
		switch (type) {
		case LogType_PowerOn:
			return context.getResources().getString(R.string.powerOn);
			
		case LogType_RecordCH:
			return context.getResources().getString(R.string.error);
			
		case LogType_VLoss:
			return context.getResources().getString(R.string.videoLoss);
			
		case LogType_Sensor:
			return context.getResources().getString(R.string.sensor);
			
		case LogType_Motion:
			return context.getResources().getString(R.string.videoMotion);
			
		case LogType_Login:
			return context.getResources().getString(R.string.userLogin);
			
		case LogType_Logout:
			return context.getResources().getString(R.string.userLogout);
			
		case LogType_ConfigExport:
			return context.getResources().getString(R.string.exportConfiguration);
			
		case LogType_ConfigDefault:
			return context.getResources().getString(R.string.error);
			
		/*Andi055+ S solve some undefined log*/
		case LogType_ConfigImport:
			return context.getResources().getString(R.string.importConfiguration);

		case LogType_HDDFormat:
			return context.getResources().getString(R.string.hddFormat);
			
		case LogType_HDDSet:
			return context.getResources().getString(R.string.setHddRecordFlag);
			
		case LogType_Upgrade:
			return context.getResources().getString(R.string.systemUpgrade);
			
		case LogType_Backup:
			return context.getResources().getString(R.string.backup);
			
		case LogType_ChangeAdminPass:
			return context.getResources().getString(R.string.setAdminPassword);
		/*Andi055+ E solve some undefined log*/
			
		case LogType_LogClear:
			return context.getResources().getString(R.string.clearLogs);
			
		case LogType_LogExport:
			return context.getResources().getString(R.string.exportLogs);
			
		case LogType_ChangeDateTime:
			return context.getResources().getString(R.string.changeDateTime);
			
		case LogType_ChangeRecordSetting:
			return context.getResources().getString(R.string.chageRecordConfig);
			
		case LogType_NoHDD:
			return context.getResources().getString(R.string.noHdd);
			
		case LogType_HDDFull:
			return context.getResources().getString(R.string.hddFull);
			
		case LogType_HDDError:
			return context.getResources().getString(R.string.hddError);
			
		case LogType_MCUError:
			return context.getResources().getString(R.string.mcuError);
			
		case LogType_SystemError:
			return context.getResources().getString(R.string.systemError);
			
		case LogType_WriteError:
			return context.getResources().getString(R.string.writeError);
			
		case LogType_Reboot:
			return context.getResources().getString(R.string.reboot);
			
		case LogType_VLossStop:
			return context.getResources().getString(R.string.videoLossStop);
			
		case LogType_SensorStop:
			return context.getResources().getString(R.string.sensorStop);
			
		case LogType_MotionStop:
			return context.getResources().getString(R.string.videoMotionStop);	
			
		case LogType_PowerOff:
			return context.getResources().getString(R.string.powerOff);

		/*Andi+ S New log type*/
		case LogType_II:
			return context.getResources().getString(R.string.NetIn);
		case LogType_IO:
			return context.getResources().getString(R.string.NetOut);
		case LogType_LR:
			return context.getResources().getString(R.string.lineDetection);
		case LogType_FR:
			return context.getResources().getString(R.string.fieldDetection);
		case LogType_PP:
			return context.getResources().getString(R.string.peopleCounting);
		/*Andi+ E New log type*/
		}
	
		return "Undefined";
	}
}
