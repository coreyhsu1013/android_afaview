package remotedvr.swiftconnection.dvr;


import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.VideoLossChangedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.VideoMotionChangedEventArgs;

public class Preference {

    private int m_id = -1;
    private int m_divide = 4;

    private int m_videoChbits = 15;
    private int m_audioChBits = 0;
    private boolean isAutoAudio = false;
    private boolean isMuted = false;
    private int m_visualID = 0;
    private long m_markStartTime = 0;
    private long m_markEndTime = 0;
    private long m_timeBoundary = 0;
    private String m_host = "";
    private String m_port = "";

    private int m_lastActiveVideoChbits = 15;
    private int m_lastActiveAudioChbits = 0;

    private VideoMotionChangedEventArgs m_motionState;
    private VideoLossChangedEventArgs m_vlossState;

    private int m_streamActive = 0; // 1: main stream, 0: sub stream

    public Preference() {
    }

    public void setID(int id) {
        m_id = id;
    }

    // set different divide for onvif/DVR
    public void setPreferenceForIPCam() {
        m_divide = 1;
        m_videoChbits = 1;
        m_lastActiveVideoChbits = 1;
    }

    public int getID() {
        return m_id;
    }

    public void setDivide(int divide) {
        m_divide = divide;
    }

    public int getDivide() {
        return m_divide;
    }

    public void setVideoChbits(int videoChbits) {
        m_videoChbits = videoChbits;
    }

    public int getVideoChbits() {
        return m_videoChbits;
    }

    public void setAudioChBits(int audioChBits) {
        m_audioChBits = audioChBits;
    }

    public int getAudioChBits() {
        return m_audioChBits;
    }

    public boolean getIsAutoAudio() {
        return isAutoAudio;
    }

    public void setAutoAudio(boolean autoAudio) {
        isAutoAudio = autoAudio;
    }

    public boolean getIsMuted() {
        return isMuted;
    }

    public void setMuted(boolean muted) {
        isMuted = muted;
    }

    public void setVisualID(int visualID) {
        m_visualID = visualID;
    }

    public int getVisualID() {
        return m_visualID;
    }

    public void setMarkStartTime(long time) {
        m_markStartTime = time;
    }

    public long getMarkStartTime() {
        return m_markStartTime;
    }

    public void setMarkEndTime(long time) {
        m_markEndTime = time;
    }

    public long getMarkEndTime() {
        return m_markEndTime;
    }

    public void setTimeBoundary(long time) {
        m_timeBoundary = time;
    }

    public long getTimeBoundary() {
        return m_timeBoundary;
    }

    public void setHost(String host) {
        m_host = host;
    }

    public String getHost() {
        return m_host;
    }

    public void setPort(String port) {
        m_port = port;
    }

    public String getPort() {
        return m_port;
    }

    public void setLastActiveVideoChbits(int lastActiveVideoChbits) {
        m_lastActiveVideoChbits = lastActiveVideoChbits;
    }

    public int getLastActiveVideoChbits() {
        return m_lastActiveVideoChbits;
    }

    public void setLastActiveAudioChbits(int lastActiveAudioChbits) {
        m_lastActiveAudioChbits = lastActiveAudioChbits;
    }

    public int getLastActiveAudioChbits() {
        return m_lastActiveAudioChbits;
    }

    public void setVideoMotionState(VideoMotionChangedEventArgs state) {
        m_motionState = state;
    }

    public VideoMotionChangedEventArgs getVideoMotionState() {
        return m_motionState;
    }

    public void setVideoLossState(VideoLossChangedEventArgs state) {
        m_vlossState = state;
    }

    public VideoLossChangedEventArgs getVideoLossState() {
        return m_vlossState;
    }

    public void setStreamActive(int value) {
        m_streamActive = value;
    }

    public int getStreamActive() {
        return m_streamActive;
    }

}
