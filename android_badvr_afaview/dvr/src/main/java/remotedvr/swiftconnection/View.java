package remotedvr.swiftconnection;

public class View {

    public static final int Divide1X1 = 0x0010;
    public static final int Divide2x2 = 0x0011;
    public static final int Divide3x3 = 0x0012;
    public static final int Divide4x4 = 0x0013;

    protected int mChannel;
    protected int mDivide;
    protected int mWidth;
    protected int mHeight;
    protected int mX;
    protected int mY;
    
    View(int channel, int x, int y, int width, int height) {
        
        mChannel = channel;
        mWidth   = width;
        mHeight  = height;
        mX       = x;
        mY       = y;
    }
    
    View(int channel) {
        mChannel = channel;
    }

    public int Channel() {
        return mChannel;
    }
    
    public int Width() {
        return mWidth;
    }
    
    public int Height() {
        return mHeight;
    }
    
    public int X() {
        return mX;
    }
    
    public int Y() {
        return mY;
    }
}
