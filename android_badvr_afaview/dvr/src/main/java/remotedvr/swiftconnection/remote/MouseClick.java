package remotedvr.swiftconnection.remote;

public enum MouseClick {
    LeftClick(0x01),
    RightClick(0x02),
    MiddleClick(0x04),
    LeftDoubleClick(0x07);

    private int m_code;

    MouseClick(int code) {
        m_code = code;
    }

    public int getCode() {
        return m_code;
    }
}
