package remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args;


import android.os.Parcel;
import android.os.Parcelable;

import remotedvr.swiftconnection.Native.NativeObject;

/**
 * @brief Contains state information and event data associated with a <b>VideoLossChangedEvent</b> event.
 */
public class VideoLossChangedEventArgs extends NativeObject implements Parcelable {
	public static final String TAG = "_VideoLossChangedEventArgs__";

	protected int[] mActive;
	protected int[] mDeactive;
	
	public VideoLossChangedEventArgs(int[] active, int[] dective) {
		mActive = active;
		mDeactive = dective;
	}

	protected VideoLossChangedEventArgs(Parcel in) {
		mActive = in.createIntArray();
		mDeactive = in.createIntArray();
	}

	public static final Creator<VideoLossChangedEventArgs> CREATOR = new Creator<VideoLossChangedEventArgs>() {
		@Override
		public VideoLossChangedEventArgs createFromParcel(Parcel in) {
			return new VideoLossChangedEventArgs(in);
		}

		@Override
		public VideoLossChangedEventArgs[] newArray(int size) {
			return new VideoLossChangedEventArgs[size];
		}
	};

	@Override
	protected void nativeRelease() {
		// do nothing
	}
	
	/**
	 * @name Fields
	 */
	
	/**
	 * Gets channels that video is from non-video-loss to video-loss state.
	 */
	public int[] getActive() {
		
		return mActive;
	}
	
	/**
	 * Gets channels that video is from video-loss to non-video-loss state.
	 */
	public int[] getDeactive() {
		
		return mDeactive;
	}


	@Override
	public int describeContents() {
		return 0;
	}

	@Override
	public void writeToParcel(Parcel parcel, int i) {
		parcel.writeIntArray(mActive);
		parcel.writeIntArray(mDeactive);
	}
}
