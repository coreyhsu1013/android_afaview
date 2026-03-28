package remotedvr.swiftconnection.Native.LibMedia.VideoDecoder;

import android.graphics.Rect;

import remotedvr.swiftconnection.Type.Size;
import remotedvr.swiftconnection.Native.NativeObject;


public class FFMpegVideoDecoder extends NativeObject {

	public static final String TAG = "__FFMpegVideoDecoder__";

	protected  native  long nativeInit();
	public FFMpegVideoDecoder() {
		
		super();
		nativeInit();
	}

	@Override
	protected native void nativeRelease();
	
	
	public native boolean Decode(byte[] input, int inputSize, int format, byte output[], int stride[], Size resolution, Rect cropped);
}
