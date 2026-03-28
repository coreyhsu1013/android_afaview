package remotedvr.swiftconnection.Native.LibMedia.AudioDecorder;

import java.nio.ByteBuffer;

public class LPCMAudioDecoder extends AudioDecoder {

	public static final String TAG = "__LPCMAudioDecoder__";

	protected  native  long nativeInit();
	public LPCMAudioDecoder() {
		
		super();
		nativeInit();
	}

	@Override
	protected native void nativeRelease();
	
	
	protected native boolean Decode(ByteBuffer in, ByteBuffer out, int channels, Integer bitDepth, Integer sampleRate);
	
	@Override
	public boolean decode(ByteBuffer in, ByteBuffer out, int channels, Integer bitDepth, Integer sampleRate) {
			
		Decode(in, out, channels, bitDepth, sampleRate);
		return false;
	}
}
