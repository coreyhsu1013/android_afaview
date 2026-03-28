package remotedvr.swiftconnection.remote;

public enum IRCommand {
    Record(0x0B),
    Lock(0x0C),
    _1(0x1F),
    _2(0x1C),
    _3(0x1D),
    _4(0x1A),
    _5(0x59),
    _6(0x40),
    _7(0x16),
    _8(0x46),
    _9(0x19),
    _0(0x0D),
    _l0Plus(0x4B),
    MenuPause(0x5F),
    Escape(0x4F),
    UpSlow(0x5B),
    DownStop(0x5C),
    LeftRewind(0x5E),
    RightForward(0x4E),
    EnterMode(0x5A),
    Play(0x57),
    Preset(0x56),
    PIP(0x41),
    OSD(0x52),
    Auto(0x05),
    IrisOpen(0x02),
    Zoom(0x4A),
    PTZ(0x53),
    Tour(0x00),
    IrisClose(0x54),
    _2x2(0x5D),
    _3x3(0x4D),
    _13ch(0x55),
    _4x4(0x06),
    Mute(0x01);

    private int m_code;

    IRCommand(int code) {
        m_code = code;
    }

    public int getCode() {
        return m_code;
    }
}
