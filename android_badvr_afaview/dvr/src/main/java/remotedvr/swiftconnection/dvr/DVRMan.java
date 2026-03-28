package remotedvr.swiftconnection.dvr;


import remotedvr.swiftconnection.Native.LibMedia.MediaDispatcher;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Stream.PeerStream;

public class DVRMan {
    private Peer m_peer;
    private State m_state;
    private PeerStream m_liveStream;
    private PeerStream m_playStream;
    private MediaDispatcher m_mediaDispatcher;

}
