package remotedvr.swiftconnection.Native;


import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.CompletedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.ErrorOccurredEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.ProgressChangedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.VideoLossChangedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.VideoMotionChangedEventArgs;

public class NativeBaseObject extends NativeObject{

	protected NativeBaseObject() {

		super();
	}
	
	@Override
	protected void nativeRelease() {
	}

	public int mId;
	protected VideoArrivedEventListener     mVideoArrivedEventListener;
	protected AudioArrivedEventListener     mAudioArrivedEventListener;
	protected BackupProgressChangedListener mBackupProgressChangedListener;
	protected CompletedListener             mCompletedListener;
	protected VideoLossChangedListener      mVideoLossChangedListener;
	protected VideoMotionChangedListener    mVideoMotionChangedListener;
	protected ErrorOccurredListener         mErrorOccurredListener;
	
	
	/**
	 * @name Events
	 */

	/**
	 * Occurs when receive a video frame.
	 */
	public interface VideoArrivedEventListener {	
		void onVideoArrived(NativeBaseObject object, int mId, long dateTime);
	}
	
	/**
	 * Occurs when receive audio samples.
	 */
	public interface AudioArrivedEventListener {
		void onAudioArrived(NativeBaseObject object, int mId);
	}
	
	/**
	 * Occurs when backup progress has changed.
	 */
	public interface BackupProgressChangedListener {
		void onProgressChanged(NativeBaseObject object, int mId, ProgressChangedEventArgs args);
	}
	
	/**
	 * Occurs when end of objecting.
	 */
	public interface CompletedListener {
		void onCompleted(NativeBaseObject object, int mId, CompletedEventArgs args);
	}
	
	public interface VideoLossChangedListener {
		void onVideoLossChanged(NativeBaseObject object, int mId, VideoLossChangedEventArgs args);
	}
	
	public interface VideoMotionChangedListener {
		void onVideoMotionChanged(NativeBaseObject object, int mId, VideoMotionChangedEventArgs args);
	}

	public interface ErrorOccurredListener {
		void onErrorOccurred(NativeBaseObject object, int mId, ErrorOccurredEventArgs args);
	}
	
	
	protected void addVideoArrivedEventListener(int mId, VideoArrivedEventListener l) {
		// pass listener to native-level here.
	}
	
	protected void addAudioArrivedEventListener(int mId, AudioArrivedEventListener l) {
		// pass listener to native-level here.
	}
	
	protected void addBackupProgressChangedListener(int mId, BackupProgressChangedListener l) {
		// pass listener to native-level here.
	}
	
	protected void addCompletedListener(int mId, CompletedListener l) {
		// pass listener to native-level here.
	}
	
	protected void addVideoLossChangedListener(int mId, VideoLossChangedListener l) {
		// pass listener to native-level here.
	}
	
	protected void addVideoMotionChangedListener(int mId, VideoMotionChangedListener l) {
		// pass listener to native-level here.
	}
	
	protected void addErrorOccurredListener(int mId, ErrorOccurredListener l) {
		// pass listener to native-level here.
	}
	
	
	
	public void setVideoArrivedEventListener(int mId, VideoArrivedEventListener l) {

		mVideoArrivedEventListener = l;
		this.mId = mId;
		addVideoArrivedEventListener(mId, l);
	}

	public void setAudioArrivedEventListener(int mId, AudioArrivedEventListener l) {
		
		mAudioArrivedEventListener = l;
		this.mId = mId;
		addAudioArrivedEventListener(mId, l);
	}

	public void setBackupProgressChangedListener(int mId, BackupProgressChangedListener l) {
		
		mBackupProgressChangedListener = l;
		this.mId = mId;
		addBackupProgressChangedListener(mId, l);
	}
	
	
	public void setCompletedListener(int mId, CompletedListener l) {
		
		mCompletedListener = l;
		this.mId = mId;
		addCompletedListener(mId, l);
	}
	
	public void setVideoLossChangedListener(int mId, VideoLossChangedListener l) {
			
		mVideoLossChangedListener = l;
		this.mId = mId;
		addVideoLossChangedListener(mId, l);
	}
	
	public void setVideoMotionChangedListener(int mId, VideoMotionChangedListener l) {
		
		mVideoMotionChangedListener = l;
		this.mId = mId;
		addVideoMotionChangedListener(mId, l);
	}
	
	public void setErrorOccurredListener(int mId, ErrorOccurredListener l) {
		
		mErrorOccurredListener = l;
		this.mId = mId;
		addErrorOccurredListener(mId, l);
	}
}
