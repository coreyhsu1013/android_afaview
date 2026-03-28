package remotedvr.swiftconnection.Native.PeerSDK.Peer.Scheduler;


import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;

public class PeerScheduler extends NativeBaseObject {
	
	public static final String TAG = "__PeerScheduler__";

	protected  native void nativeInit(long peer);
	@Override
	protected native void nativeRelease();

	public PeerScheduler(Peer peer) {
		
		super();
		nativeInit(peer.getNativeAddress());
	}
	
	public PeerScheduler(long peer) {
		
		super();
		nativeInit(peer);
	}
	/*
	protected void finalize() throws Throwable {
		
		super.finalize();
		nativeRelease();
	}
	*/
}
