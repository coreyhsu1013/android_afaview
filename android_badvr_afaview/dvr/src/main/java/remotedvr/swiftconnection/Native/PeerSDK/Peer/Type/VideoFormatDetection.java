package remotedvr.swiftconnection.Native.PeerSDK.Peer.Type;

/**
 * @brief Specifies the video format detection method.
 */

public class VideoFormatDetection {

	/**
	 * Indicates the video format is detected by source video.
	 */
	public static final int VideoFormatDetection_Auto = 0;
	
	/**
	 * Indicates the video format is NTSC.
	 */
	public static final int VideoFormatDetection_FixedNTSC = 1;
	
	/**
	 * Indicates the video format is PAL.
	 */
	public static final int VideoFormatDetection_FixedPAL = 2;
	
	/**
	 * Indicates the video format is decided by DIP switch (usually in rear panel).
	 */
	public static final int VideoFormatDetection_DIP = 3;
	
	/**
	 * 
	 */
}
