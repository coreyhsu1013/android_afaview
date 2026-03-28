package remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args;


import android.os.Parcel;
import android.os.Parcelable;

import remotedvr.swiftconnection.Native.NativeObject;

/**
 * @brief Contains state information and event data associated with a <b>VideoMotionChangedEvent</b> event.
 */

public class VideoMotionChangedEventArgs extends NativeObject implements Parcelable {

	protected int[] mActive;
	protected int[] mDeactive;

	public VideoMotionChangedEventArgs(int[] active, int[] dective) {

		mActive = active;
		mDeactive = dective;
	}

	protected VideoMotionChangedEventArgs(Parcel in) {
		mActive = in.createIntArray();
		mDeactive = in.createIntArray();
	}

	public static final Creator<VideoMotionChangedEventArgs> CREATOR = new Creator<VideoMotionChangedEventArgs>() {
		@Override
		public VideoMotionChangedEventArgs createFromParcel(Parcel in) {
			return new VideoMotionChangedEventArgs(in);
		}

		@Override
		public VideoMotionChangedEventArgs[] newArray(int size) {
			return new VideoMotionChangedEventArgs[size];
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
	 * Gets channels that video is from non-motion to motion state.
	 */
	public int[] getActive() {
		
		return mActive;
	}	
	
	/**
	 * Gets channels that video is from motion to non-motion state.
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
