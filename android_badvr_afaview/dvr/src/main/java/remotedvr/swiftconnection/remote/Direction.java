package remotedvr.swiftconnection.remote;

public enum  Direction {
    Up(0x00, 0x01),
    Down(0x00, 0xff),
    Left(0xff, 0x00),
    LeftUp(0xff, 0x01),
    LeftDown(0xff, 0xff),
    Right(0x01, 0x00),
    RightUp(0x01, 0x01),
    RightDown(0x01, 0xff),
    None(0x0a, 0xa0);

    private int m_codeX;
    private int m_codeY;

    Direction(int codeX, int codeY) {
        m_codeX = codeX;
        m_codeY = codeY;
    }

    public int getCodeX() {
        return m_codeX;
    }

    public int getCodeY() {
        return m_codeY;
    }

}
