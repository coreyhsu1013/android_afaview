package remotedvr.swiftconnection.Native.PeerSDK.Peer.Stream;


import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;

import remotedvr.swiftconnection.Native.LibMedia.MediaDispatcher;
import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;
import remotedvr.swiftconnection.dvr.AppUtility;
import remotedvr.swiftconnection.dvr.DeviceType;

public class PeerStream extends NativeBaseObject {
	public interface PeerStreamInterface {
		void beginFileMoving();
		void finishFileMoving(boolean isSuccessful);
		void CompletedSavingBackupFileWithRecordDate(String recordDate, String fileName, int fileSize, int channel, String uploadedDate);
	}

	public Context mContext;
    public boolean firstFrameGot = false;
    public int connectStatus = StreamConntectStatus.None;
    public PeerStreamInterface mPeerStreamInterface = null;
	private HashMap<String, String> mBackupFileNameMap = new HashMap<>();
    
    public static class StreamConntectStatus {
        final static public int None      = 0x0;
        final static public int Prepare   = 0x1;
        final static public int Streaming = 0x2;
        final static public int Error     = 0x3;
    }

    protected native void nativeInit(int mId, int sType);

    @Override
	protected native void nativeRelease();

	protected native void deleteListener();


    public PeerStream(Context context) {
        this(context, DeviceType.DVR.getId());
    }

	public PeerStream(Context context, int nMethod) {
		this(context, -1, nMethod);
	}

	public PeerStream(Context context, int mId, int nMethod) {
		super();
		this.mContext = context;
		nativeInit(mId, nMethod);
	}

	/**
	 * Must be called manually.
	 */
	public void release() {
		
		nativeRelease();
	}

	public void deleteStreamListener() {
		deleteListener();
	}
	
	public native void doBackup(String ip, String path, String markInTime, String nowInTime, String markInEndTime);
	
	public native void setDispatcher(MediaDispatcher dispatcher);

	@Override
	protected native void addVideoArrivedEventListener(int mId, VideoArrivedEventListener l);
	
	@Override
	protected native void addAudioArrivedEventListener(int mId, AudioArrivedEventListener l);

	@Override
	protected native void addBackupProgressChangedListener(int mId, BackupProgressChangedListener l);
	
	@Override
	protected native void addCompletedListener(int mId, CompletedListener l);

	@Override
    protected native void addErrorOccurredListener(int mId, ErrorOccurredListener l);


	/**
	 * @name Methods
	 */
	
	/**
	 * Start to receive streaming
	 * @return A value that represents the error.
	 */
	public native boolean start();
	
	/**
	 * Create a stream for backup.
	 * @param [in]  active  Active stream (0 through Available - 1).
	 * @return  A value that represents the error.
	 */
	public native boolean setActive(int active);
	
	/**
	 * Set video/audio bit mask of the streaming.
	 * @param [in]  videoMask    Start time of the recording segment.
	 * @param [in]  audioMask    End time of the recording segment.
	 * @return  A value that represents the error.
	 */
	public native boolean setChannelMask(int videoMask, int audioMask);
	
	/**
	 * Play with normal speed (1.0).
	 * @return  A value that represents the error.
	 */
	public native boolean play();
	
	/**
	 * Pause the playback.
	 * @return  A value that represents the error.
	 */
	public native boolean pause();
	
	/**
	 * Play next video frame.
	 * @return  A value that represents the error.
	 */
	public native boolean step();
	
	/**
	 * Seek to specific time.
	 * @param [in]  time  Time.
	 * @return  A value that represents the error.
	 */
	public native boolean seek(DateTime time);
	
	/**
	 * Set playback speed.
	 * @param [in]  speed  Playback speed (1.0 is 1x speed, negative speed to rewind).
	 * @return  A value that represents the error.
	 */
	public native boolean setSpeed(double speed);
	
	/**
	 * Calculate backup required space.
	 * @param [in]  space  Required space (bytes).
	 * @return  A value that represents the error.
	 */
	public native long calculateRequiredSpace();
	
	/**
	 * Set stream download speed limit.
	 * @param [in]  limit  Network download limit (bytes); 0 represents unlimit speed.
	 * @return  A value that represents the error.
	 */
	public native boolean setDownloadLimit(long limit);
	
	/**
	 * Delete the <b>PeerStream</b> instance.
	 * @return  A value that represents the error.
	 */
	public native boolean dispose();
	
	
	/**
	 * @name Field
	 */
	
	
	/**
	 * Gets available stream number.
	 */
	public native int getAvailable();
	
	/**
	 * Gets current active stream (0 through Available - 1).
	 */
	public native int getActive();
	
	/**
	 * Gets a value that indicates whether the stream support seek capacity.
	 */
	public native boolean getCanSeek();
	
	/**
	 * Gets current playback speed.
	 */
	public native double getSpeed();
	
	/**
	 * Gets current download limit.
	 */
	public native long getDownloadLimit();
	
	/**
	 * Gets current download speed rate (in bytes).
	 * 
	 */
	public native long getDownloadRate();


	public void receiveFrames(int receivedFrames) {
//		Log.e(PeerStream.class.getName(), String.format("ReceivedFrames = %d", receivedFrames));
	}

	public void setPeerStreamInterface(PeerStreamInterface peerStreamInterface) {
		this.mPeerStreamInterface = peerStreamInterface;
	}

	public void CompletedSavingBackupFileWithRecordDate(String recordDate, String fileName, int fileSize, int channel, String uploadedDate) {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
			if (mPeerStreamInterface != null)
			{
				mPeerStreamInterface.beginFileMoving();
			}

			String backupFileName = mBackupFileNameMap.get(Integer.toString(channel));
			File backupFile = new File(fileName);
			if (backupFile.exists())
			{
				FileInputStream fileInputStream = null;
				try {
					fileInputStream = new FileInputStream(backupFile);
					Uri backupUri = AppUtility.getMediaStoreInsertUri(backupFileName, "video/mp4", this.mContext);
					if (backupUri != null)
					{
						OutputStream outputStream = null;
						try {
							outputStream = this.mContext.getContentResolver().openOutputStream(backupUri);

							if (outputStream != null) {
								byte[] buf = new byte[8192];
								int length;
								while ((length = fileInputStream.read(buf)) > 0) {
									outputStream.write(buf, 0, length);
								}
							}
						} catch (IOException e) {
							e.printStackTrace();
						} finally {
							if (outputStream != null)
							{
								try {
									outputStream.close();
								}
								catch (IOException e) {
									e.printStackTrace();
								}
							}
						}
					}
					else
					{
						if (mPeerStreamInterface != null)
						{
							mPeerStreamInterface.finishFileMoving(false);
						}
					}
				}
				catch(IOException e)
				{
					e.printStackTrace();
				}
				finally
				{
					if (fileInputStream != null)
					{
						try {
							fileInputStream.close();
						}
						catch (IOException e) {
							e.printStackTrace();
						}
					}

					backupFile.delete();

					if (mPeerStreamInterface != null)
					{
						mPeerStreamInterface.finishFileMoving(true);
						this.mPeerStreamInterface.CompletedSavingBackupFileWithRecordDate(recordDate, backupFileName, fileSize, channel, uploadedDate);
					}
				}
			}
			else
			{
				if (mPeerStreamInterface != null)
				{
					mPeerStreamInterface.finishFileMoving(false);
				}
			}

			mBackupFileNameMap.remove(Integer.toString(channel));
		}
		else
		{
			if (mPeerStreamInterface != null)
			{
				this.mPeerStreamInterface.CompletedSavingBackupFileWithRecordDate(recordDate, fileName, fileSize, channel, uploadedDate);
			}
		}
	}

	public String GetMediaStoreUriPath(String path, String ip, int index, String markInTime, String markInEndTime, int splitIndex) {
		String backupFileName;
		String result;
		if (splitIndex <= 0)
		{
			backupFileName = String.format("%s_CH%02d_%s_%s.mp4", ip, index, markInTime, markInEndTime);
			result = String.format("%s/%s", path, backupFileName);
		}
		else
		{
			backupFileName = String.format("%s_CH%02d_%s_%s(%d).mp4", ip, index, markInTime, markInEndTime, splitIndex);
			result = String.format("%s/%s", path, backupFileName);
		}

		mBackupFileNameMap.put(Integer.toString(index), backupFileName);

		return result;
	}

	public void CheckError(boolean result)
	{
		Log.e("", "");
	}
}
