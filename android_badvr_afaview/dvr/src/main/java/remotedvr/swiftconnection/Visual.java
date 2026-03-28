package remotedvr.swiftconnection;


public class Visual {

    public static final String TAG = "__Visual__";

    protected View[] mViews;

    
    protected int mWidth;
    protected int mHeight;
    protected int mX;
    protected int mY;

    Visual(int startChannel, int divide, int colStride, int x, int y, int width, int height) {

        mWidth  = width;
        mHeight = height;
        mX      = x;
        mY      = y;
        
        int w = mWidth  / colStride;
        int h = mHeight / colStride;
        
       
        
        mViews = new View[divide];
        for (int i = 0; i < divide; i++) {
            
            int offsetX = i % colStride;
            int offsetY = i / colStride;
            mViews[i] = new View(i + startChannel, mX + w*offsetX, mY + h*offsetY, w, h);
            //Log.i(TAG, "Visaul: view index=" + i + ", channel=" + (i + startChannel));
        }
    }
    
    Visual(int startChannel, int divide, int colStride, int x, int y, int width, int height, int viewCount, int channels) {

        mWidth  = width;
        mHeight = height;
        mX      = x;
        mY      = y;

        int w = mWidth  / colStride;
        int h = mHeight / colStride;
        mViews = new View[viewCount];
        for (int i = 0; i < viewCount; i++) {
            
            int offsetX = i % colStride;
            int offsetY = i / colStride;
            int ch = i + startChannel < channels ? i + startChannel : -1;
            mViews[i] = new View(ch, mX + w*offsetX, mY + h*offsetY, w, h);
        }
    }
    
    Visual(GLPanel glView, int startChannel, int count, int col) {
        
        mWidth  = glView.getWidth();
        mHeight = glView.getHeight() * 9 / 16;
        mX      = 0;
        mY      = (glView.getHeight() - mHeight) / 2;
        
        int w = mWidth  / col;
        int h = mHeight / col;
        mViews = new View[count];
        for (int i = 0; i < count; i++) {
            
            int offsetX = i % col;
            int offsetY = i / col;
            mViews[i] = new View(i + startChannel, mX + w*offsetX, mY + h*offsetY, w, h);
            //Log.i(TAG, "Visaul: view index=" + i + ", channel=" + (i + startChannel));
        }
    }
    

    public View[] Views() {
        return mViews;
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
