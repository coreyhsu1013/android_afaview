package remotedvr.swiftconnection.Native.LibMedia;


import android.view.Surface;

import remotedvr.swiftconnection.AudioRender;
import remotedvr.swiftconnection.GLPanel;
import remotedvr.swiftconnection.Native.NativeObject;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;
import remotedvr.swiftconnection.NativeGLRender;
import remotedvr.swiftconnection.dvr.Preference;

public class MediaDispatcher extends NativeObject {

	public static final String TAG = "__MediaDispatcher__";

	public static int BeAbleToUsingHardwareDecodingCount = 1;

	protected VideoDecodeEventListener           mVideoDecodeEventListener;
	protected AudioDecodeEventListener           mAudioDecodeEventListener;
	
	byte[][][] mVideoBuffer;
	byte[]     mAudioBuffer;

	public MediaDispatcher(int channels, int core, GLPanel glView, AudioRender audioRender) {
		
		super();
		
		mVideoBuffer = new byte[channels][3][]; // change (de = 3)
		mAudioBuffer = new byte[1024 * 8];

		
		nativeInit(channels, core, mVideoBuffer, glView, mAudioBuffer, audioRender);
	}

	public MediaDispatcher(int channels, int core, NativeGLRender glRender, AudioRender audioRender) {

		super();

		mVideoBuffer = new byte[channels][3][]; // change (de = 3)
		mAudioBuffer = new byte[1024 * 8];

		nativeInit2(channels, core, mVideoBuffer, glRender, mAudioBuffer, audioRender, glRender.getRender());
	}
	
	
	protected  native  void nativeInit(int channels, int core,  byte[][][] vobuffer, GLPanel glView, 	byte[] aoBuffer, AudioRender audioRender);

	protected  native  void nativeInit2(int channels, int core, byte[][][] vobuffer, NativeGLRender glRender, byte[] aoBuffer, AudioRender audioRender, long nativeGLRender);

	public  native  void setSurfaces(int channels, Surface[] surfaces);

	@Override
	protected native void nativeRelease();
	
	public void release() {

		nativeRelease();
	}
	
	/**
	 * Get DateTime instance of the newest decoded frame
	 */
	public native DateTime getVideoTimeStamp(int index);
	
	
	public native void setGLView(GLPanel glView);
	public native void setVideoRender(NativeGLRender glRender);
	public native void setAudioRender(AudioRender render);
	
	//Andi111+ crash avoidance
	public native void setHQ(int nIsHQ);
	public native boolean getUsingHardwareDecoding();
	public native void setUsingHardwareDecoding(boolean usingHardwareDecoding, int[] usingHardwareDecodingChannels);

	public void HWDecodingFaild() {

	}

	/**
	 * Event
	 */
	
	/**
	 * Occurs when decode a video frame.
	 */
	public interface VideoDecodeEventListener {	
		void onVideoDecode(MediaDispatcher dispatcher);
	}
	

	/**
	 * Occurs when decode a audio frame.
	 */
	public interface AudioDecodeEventListener {	
		void onAudioDecode(MediaDispatcher dispatcher);
	}
	
	protected native void addVideoDecodeEventListener(VideoDecodeEventListener l);
	protected native void addAudioDecodeEventListener(AudioDecodeEventListener l);
	
	public void setVideoDecodeEventListener(VideoDecodeEventListener l) {
		
		mVideoDecodeEventListener = l;
		addVideoDecodeEventListener(l);
	}

	public void setAudioDecodeEventListener(AudioDecodeEventListener l) {
		
		mAudioDecodeEventListener = l;
		addAudioDecodeEventListener(l);
	}

	public int[] getUsingHardwareDecodingChannels(Preference preference)
	{
		int[] usingHardwareDecodingChannels = new int[MediaDispatcher.BeAbleToUsingHardwareDecodingCount];
		int runCount = 0;
		for (int i = preference.getVisualID() * preference.getDivide(); i < preference.getVisualID() * preference.getDivide() + preference.getDivide(); i++)
		{
			if (runCount < MediaDispatcher.BeAbleToUsingHardwareDecodingCount)
			{
				usingHardwareDecodingChannels[runCount] = i;
			}
			else
			{
				break;
			}
			runCount++;
		}

		return usingHardwareDecodingChannels;
	}
}
