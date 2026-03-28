package remotedvr.swiftconnection.Native.LibMedia.AudioDecorder;


import remotedvr.swiftconnection.Native.NativeObject;

import java.nio.ByteBuffer;


public abstract class AudioDecoder extends NativeObject {

	public AudioDecoder() {
		
		super();
	}
	
	public abstract boolean decode(ByteBuffer in, ByteBuffer out, int channels, Integer bitDepth,  Integer sampleRate);
}
