package remotedvr.swiftconnection.Native.PeerSDK.Peer.LogList.Type;

/**
 * @brief Specifies flags of HDD.
 */
public class HDDFlag {

	/**
	 * Indicates no flag is set.
	 */
	public static int HDDFlag_None = 0;

	/**
	 * Indicates a read-only HDD.
	 */
	public static int HDDFlag_ReadOnly = 1;

	/**
	 * Indicates a writable HDD.
	 */
	public static int HDDFlag_Writable = 2;

	/**
	 * Indicates a writable and overwritable HDD.
	 */
	public static int HDDFlag_Overwritable = 3;
}
