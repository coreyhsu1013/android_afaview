package remotedvr.swiftconnection;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.PointF;
import android.graphics.RectF;
import android.net.Uri;
import android.opengl.GLES20;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore.Images;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;

import androidx.annotation.RequiresApi;

import com.icatchinc.dvr.library.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.concurrent.locks.ReentrantLock;

import javax.microedition.khronos.opengles.GL10;

import remotedvr.swiftconnection.Native.ICatchScreenshotConfig;
import remotedvr.swiftconnection.Native.LibMedia.VideoPixelFormat;
import remotedvr.swiftconnection.Native.NativeObject;
import remotedvr.swiftconnection.Type.Size;
import remotedvr.swiftconnection.dvr.AppUtility;


public class NativeGLRender extends NativeObject {

    public static final String TAG= "__NativeGLRender__";

    protected long mRender = 0x0; // JObject
    protected long m_osdDrawing = 0x0;

    public final int BYTE_PER_FLOAT = 4;

    GLPanel mGlView;

    ReentrantLock mLock = new ReentrantLock();
    
    GLHandle mHandle = null;
    
    int mViewPortX      = 0;
    int mViewPortY      = 0;
    int mViewPortWidth  = 0;
    int mViewPortHeight = 0;

    float  mZoom = 1.0f;
    PointF mZoomAjustShiftVector = new PointF();
    PointF mPrevZoomCenter = new PointF();
    PointF mTouchCenter = new PointF();
    PointF mShift = new PointF();
    
    /////////////////////////////////////////
    
    int i = 0;
    long time = 0;

    boolean mReady = false;
    
    /*Andi001+ S snapshot flag*/
    private boolean m_bDoSnapshot = false;
    private ICatchScreenshotConfig m_screenshotConf;
    private Context	m_context;
    /*Andi001+ E snapshot flag*/

    private float m_glRed;
    private float m_glGreen;
    private float m_glBlue;

    enum Extension {
        GL_OES_compressed_ETC1_RGB8_texture,
        GL_OES_compressed_paletted_texture,
        GL_AMD_compressed_3DC_texture,
        GL_AMD_compressed_ATC_texture,
        GL_ATI_texture_compression_atitc,
        GL_EXT_texture_compression_latc,
        GL_EXT_texture_compression_dxt1,
        GL_EXT_texture_compression_s3tc,
        GL_IMG_texture_compression_pvrtc;
    }

    NativeGLRender(GLPanel view, Context context) {

        super();

        String extensions = GLES20.glGetString(GL10.GL_EXTENSIONS);

        mGlView = view;

        nativeInit(false);     // new native renderer

        //andi031+ add image to galery
        m_context = context;


        m_glRed = getResource2FloatValue(R.string.glRed);
        m_glGreen = getResource2FloatValue(R.string.glGreen);
        m_glBlue = getResource2FloatValue(R.string.glBlue);
    }

    float getResource2FloatValue(int resId) {
        try {
            float v = Float.valueOf(m_context.getResources().getString(resId));
            return v;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    protected void finalize() throws Throwable {
        nativeRelease();  // delete native renderer

        //Andi110+ crash avoidance
        if(null != mHandle)
        	mHandle.release();
        super.finalize();
    }

    public void onSurfaceCreated(SurfaceHolder holder) {
        nativeOnResume(); // start render thread
    }
    
    public void onSurfaceChanged(SurfaceHolder holder, int width, int height) {
//        Log.i(TAG, "[onSurfaceChanged]");
        /////////////////////////////
        int w;
        int h;
        int x;
        int y;

//        WindowManager window = (WindowManager) m_context.getSystemService(Context.WINDOW_SERVICE);
//        Display display = window.getDefaultDisplay();
//        Point size = new Point();
//        display.getSize(size);
//        int widthOfWindow = size.x;
//        int widthOfHeight = size.y;

        if (m_context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) // portrait
        {
            w = mGlView.getWidth();
            h = mGlView.getWidth() * 3 / 4;
            x = 0;
//            y = (mGlView.getHeight() - h) / 2;
            y = 0;
        }
        else // landscape
        {
            w = mGlView.getWidth();
            h = mGlView.getHeight();
            x = 0;
            y = 0;
        }


        /*andi094+ S solve opengl not release*/
    	nativeSetSurface(null, 0, 0, 0, 0);
        /*andi094+ E solve opengl not release*/
        
        if (null != holder && null != holder.getSurface()) {
            nativeSetSurface(holder.getSurface(), x, y, w, h);
            SetViewPort(x, y, w, h);
        }
    }
    
    
    public void onSurfaceDestroyed(SurfaceHolder holder) {
        nativeOnPause(); // stop render thread
        nativeSetSurface(null, 0, 0, 0, 0);
        mReady = false;
    }
    
   boolean isReady() {
       
       return mReady;
   }
    
    public ByteBuffer beginDrawing(int width, int height, int stride[]) {
        
        mLock.lock();
        Visuals visuals = mGlView.getVisuals();
        if (visuals == null || !mReady) {
        
            Log.w(TAG, "Drawing, visuals is null");
            mLock.unlock();
            return null;
        }
        
        if (mHandle == null) {
            
            Log.w(TAG, "Video, handle is null");
            mLock.unlock();
            return null;
        }
        
        GLHandle.GLOSD osd = mHandle.osd;

        if (osd == null || (osd.size.getWidth() != width || osd.size.getHeight() != height)) {

            if (osd != null)
            {
                osd.release();
                osd = null;
            }
            osd = mHandle.new GLOSD();
            
            mHandle.osd = osd;
            
            osd.size.setWidth(width);
            osd.size.setHeight(height);
            
            GLHandle.TextureBox textureBox = mHandle.new TextureBox();
            InitTexture(width, height, textureBox);
            
            /*Andi002+ S outofmemory error avoidance*/
            try{
	            textureBox.stride = textureBox.size.getWidth() * 4;
	            osd.texBox        = textureBox; 
	            osd.osdBits       = ByteBuffer.allocate(osd.texBox.stride * osd.texBox.size.getHeight());
	
//	            System.gc();
            }catch(OutOfMemoryError e){
        		Log.e(TAG, "Entering OutOfMemory Error");
        		//continue
        		return null;
            }
            /*Andi002+ E outofmemory error avoidance*/
        }
        
        stride[0] = osd.texBox.stride;
        osd.shouldUpdate = true;
        
        if (osd.osdBits.capacity() == 0) {
         
            endDrawing();
            return null;
        }
        
        return  osd.osdBits;
    }
    
    public void endDrawing() {

        try {
            
            mLock.unlock();
        }
        
        catch (Exception e) {
            
            e.printStackTrace();
        }
    }
    
    protected boolean beginVideo(int id, int width, int height, int format, byte[][] plane, int stride[]) {

        mLock.lock();
        //Log.i(TAG, "entering native beginVideo");
        //Andi111+ crash avoidance
        Visuals visuals = (null != mGlView) ? mGlView.getVisuals() : null;
        //Andi111- crash avoidance
        //Visuals visuals = mGlView.getVisuals();
        if (visuals == null) {
        
            Log.w(TAG, "Video, visuals is null");
            mLock.unlock();
            return false;
        }

        if (mHandle == null) {
        
            Log.w(TAG, "Video, handle is null");
            mLock.unlock();
            return false;
        }

        GLHandle.GLVideo video = null;
        int index = mHandle.FindVideo(id);
        if (index >= 0)
            video = mHandle.video.get(index);

        //Andi109+ Andi130- Onvif
        //try{System.gc();} catch(Exception e){}
        if (video == null || video.format != format || video.size.getWidth() != width || video.size.getHeight() != height  || video.texBox.size() == 0)
        {
            if (video != null)
            {
                video.release();
                video = null;
            }

            video = mHandle.new GLVideo();
            if (index >= 0) {
                if (mHandle.video.size() == 0) {
                    mHandle.video.add(video);
                }
                else {
                	//andi037- remove unused variable
                    //GLVideo v = mHandle.video.set(index, video);
                	//andi037+ remove unused variable
                    mHandle.video.set(index, video);
                }
            }
            else {
                mHandle.video.add(video);
            }
            video.id          = id;
            video.format      = format;
            video.size.setWidth(width);
            video.size.setHeight(height);


            //Andi109- Onvif
            //System.gc();

            switch (format) 
            {           
            	/*andi112+ S RGB32*/
            	case VideoPixelFormat.VideoPixelFormat_RGB32:
            	{
                    GLHandle.TextureBox textureBox = mHandle.new TextureBox();
                    InitTexture(width, height, textureBox);
                    textureBox.stride = width *4;
                    video.texBox.add(textureBox);
                    for (int i = 0; i < video.texBox.size(); i++)
                    {
                        /*Andi002+ S outofmemory error avoidance*/
                    	try{
	                        video.videoBits.add(new byte[video.texBox.get(i).stride * video.texBox.get(i).size.getHeight()]);
	                        plane[i]  = video.videoBits.get(i);
	                        stride[i] = textureBox.stride;
                    	}
                    	catch(OutOfMemoryError e){
                    		Log.e(TAG, "Entering OutOfMemory Error");
                    		
//                    		System.gc();		//do cleanup first
                    		//try again
                    		try{
    	                        GLHandle.TextureBox textureBox2 = video.texBox.get(i);
    	                        video.videoBits.add(new byte[textureBox2.stride * textureBox2.size.getHeight()]);
    	                        plane[i]  = video.videoBits.get(i);
    	                        stride[i] = textureBox.stride;
                        	}
                        	catch(OutOfMemoryError ee){
                        		Log.e(TAG, "Still entering OutOfMemory Error");
	                    		//return false
	                    		return false;
                        	}
                    	}
                        /*Andi002+ E outofmemory error avoidance*/
                    }
            		
            	}
            	break;
            	/*andi112+ E RGB32*/
                case VideoPixelFormat.VideoPixelFormat_I420:
                {
//                    YuvImage yuvImage = new YuvImage(data, ImageFormat.YUV_420_888, width, height, null);
                    int scale[] = { 1, 2, 2 };
                    for (int i = 0; i < 3; i++)
                    {
                        GLHandle.TextureBox textureBox = mHandle.new TextureBox();
                            
                        InitTexture(width / scale[i], height / scale[i], textureBox);
                        textureBox.stride = textureBox.size.getWidth();
                            
                        video.texBox.add(textureBox);
                        
                    }

                    for (int i = 0; i < video.texBox.size(); i++)
                    {
                        /*Andi002+ S outofmemory error avoidance*/
                    	try{
	                        GLHandle.TextureBox textureBox = video.texBox.get(i);
	                        video.videoBits.add(new byte[textureBox.stride * textureBox.size.getHeight()]);
	                        plane[i]  = video.videoBits.get(i);
	                        stride[i] = textureBox.stride;
                    	}
                    	catch(OutOfMemoryError e){
                    		Log.e(TAG, "Entering OutOfMemory Error");
                    		
//                    		System.gc();		//do cleanup first
                    		//try again
                    		try{
    	                        GLHandle.TextureBox textureBox = video.texBox.get(i);
    	                        video.videoBits.add(new byte[textureBox.stride * textureBox.size.getHeight()]);
    	                        plane[i]  = video.videoBits.get(i);
    	                        stride[i] = textureBox.stride;
                        	}
                        	catch(OutOfMemoryError ee){
                        		Log.e(TAG, "Still entering OutOfMemory Error");
	                    		//return false
	                    		return false;
                        	}
                    	}
                        /*Andi002+ E outofmemory error avoidance*/
                    }
                }
                break;
                        
                default:
                   return false;
            }
        }
        else
        {
            for (int i = 0; i < video.texBox.size(); i++)
            {
                plane[i]  = video.videoBits.get(i);
                stride[i] = video.texBox.get(i).stride;
            }
        }

        video.shouldUpdate = true;

        return true;
    }
    
    protected void endVideo(int id) {

        try {
            mLock.unlock();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    
//    protected void setupVBOs() {
//
//        // VBO
//        GLES20.glGenBuffers(3, mHandle.vertexBuffer, 0);
//
//        // IBO
//        GLES20.glGenBuffers(1, mHandle.indexBuffer, 0);
//        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, mHandle.indexBuffer[0]);
//        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, GLHandle.Indices.capacity(), GLHandle.Indices, GLES20.GL_STATIC_DRAW);
//
//        // VBO_OSD
//        GLES20.glGenBuffers(1, mHandle.osd_vertexBuffer, 0);
//
//        // IBO_OSD
//        GLES20.glGenBuffers(1, mHandle.osd_indexBuffer, 0);
//        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, mHandle.osd_indexBuffer[0]);
//        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, GLHandle.osd_Indices.capacity(), GLHandle.osd_Indices, GLES20.GL_STATIC_DRAW);
//    }
//
    public boolean update() {
        mLock.lock();
        _update();

        /*Andi001+ S Do snapshot if needed */
        if(m_bDoSnapshot){
        	//return to normal status
        	m_bDoSnapshot = false;
        	

        	//do snapshot with the real coordinate
        	saveScreenShot();
        }
        /*Andi001+ E Do snapshot if needed */
        mLock.unlock();
        return true;
    }

    /*Andi001+ S main function for snapshot*/
    private boolean saveScreenShot() {
    	//get the snapshot
        //get the real viewport coordinate
        IntBuffer ibviewport = IntBuffer.allocate(4);
        //4 values : real x, real y, width, height
        GLES20.glGetIntegerv( GLES20.GL_VIEWPORT, ibviewport );

        int x = ibviewport.get(0);
        int y = ibviewport.get(1);
        int w = ibviewport.get(2) + ibviewport.get(0);
        int h = ibviewport.get(3) + ibviewport.get(1);

        //get the snapshot
        Bitmap bmp = grabPixels(x, y, w, h);

        String sOutFile = m_screenshotConf.m_sFileName+m_screenshotConf.m_nFileNumber+m_screenshotConf.m_sFileExt;//"myscreenshot0.png";
        m_screenshotConf.m_nFileNumber++;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveFileToExternalStorage(sOutFile, bmp);
        }
        else {
            //trying to create a file based on snapshot
            try {
                File directory;
                if (0 == m_screenshotConf.m_sFileDir.compareTo("Ext")) {
                    directory = new File(Environment.getExternalStorageDirectory() + "/" + m_screenshotConf.m_sFileSubDir);
                } else if (0 == m_screenshotConf.m_sFileDir.compareTo("Root")) {
                    directory = new File(Environment.getRootDirectory() + "/" + m_screenshotConf.m_sFileSubDir);
                } else if (0 == m_screenshotConf.m_sFileDir.compareTo("Data")) {
                    directory = new File(Environment.getDataDirectory() + "/" + m_screenshotConf.m_sFileSubDir);
                } else if (0 == m_screenshotConf.m_sFileDir.compareTo("Pic")) {
                    directory = new File(m_context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/" + m_screenshotConf.m_sFileSubDir);
                } else {
                    directory = new File(Environment.getExternalStorageDirectory() + "/" + m_screenshotConf.m_sFileSubDir);
                }
                directory.mkdirs();


                File yourFile = new File(directory, sOutFile);

                yourFile.createNewFile();

                FileOutputStream fos = new FileOutputStream(yourFile);
                CompressFormat cfFormat = (0 == m_screenshotConf.m_sFileExt.compareTo(".png") ? CompressFormat.PNG : CompressFormat.JPEG);
                bmp.compress(cfFormat, m_screenshotConf.m_nFileCompression, fos);

                fos.flush();

                fos.close();

                //save into gallery
                Images.Media.insertImage(m_context.getContentResolver(), bmp,
                        sOutFile, null);

            } catch (Exception e) {
                //print the error
                Log.e(TAG, e.getMessage());
                Log.e(TAG, "Fail to save screenshot");
                return false;
            }
        }

        return true;
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private void saveFileToExternalStorage(String displayName, Bitmap content) {
//        Uri externalUri = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
//
//        ContentValues contentValues = new ContentValues();
//        contentValues.put(MediaStore.Files.FileColumns.DISPLAY_NAME, displayName);
//        contentValues.put(MediaStore.Files.FileColumns.MIME_TYPE, "image/png");
//        contentValues.put(MediaStore.Files.FileColumns.DATE_ADDED, System.currentTimeMillis() / 1000);
//        contentValues.put(MediaStore.Files.FileColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + BuildConfig.FLAVOR);
//        contentValues.put(MediaStore.Files.FileColumns.DATE_TAKEN, System.currentTimeMillis());
//
//        Uri fileUri = m_context.getContentResolver().insert(externalUri, contentValues);

        Uri fileUri = AppUtility.getMediaStoreInsertUri(displayName, "image/png", m_context);

        if (fileUri != null)
        {
            OutputStream outputStream = null;
            try {
                outputStream = m_context.getContentResolver().openOutputStream(fileUri);
                content.compress(CompressFormat.PNG, 100, outputStream);
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                if (outputStream != null)
                {
                    try {
                        outputStream.close();
                    }
                    catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private Bitmap grabPixels(int x, int y, int w, int h) {
        int b[] = new int[w * (y + h)];
        int bt[] = new int[w * h];
        IntBuffer ib = IntBuffer.wrap(b);
        ib.position(0);
        
        //get gles buffer
        GLES20.glReadPixels(x, 0, w, y + h,
                   GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, ib);
   
        //converter
        for (int i = 0, k = 0; i < h; i++, k++) {
            for (int j = 0; j < w; j++) {
                int pix = b[i * w + j];
                int pb = (pix >> 16) & 0xff;
                int pr = (pix << 16) & 0x00ff0000;
                int pix1 = (pix & 0xff00ff00) | pr | pb;
                bt[(h - k - 1) * w + j] = pix1;
            }
        }
        //sb is final result
        Bitmap sb = Bitmap.createBitmap(bt, w, h, Bitmap.Config.ARGB_8888);
        return sb;
    }
    /*Andi001+ E main function for snapshot*/
    
    protected void _update() {
        GLES20.glClearColor(m_glRed, m_glGreen, m_glBlue, 1.0f);
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT | GLES20.GL_COLOR_BUFFER_BIT);

        GLES20.glViewport(mViewPortX, mViewPortY, mViewPortWidth, mViewPortHeight);
        
        GLES20.glEnable(GLES20.GL_TEXTURE_2D);

        //////////////////////////////////////
        Visuals visuals = mGlView.getVisuals();
        if (visuals == null) {
        
            Log.w(TAG, "visuals is null");
            return;
        }
        
        View[] view = visuals.getView();
        if (view == null) {
        
            Log.w(TAG, "get no view");
            return;
        }


        for (int i = 0; i < view.length; i++) {

            int id = mHandle.FindVideo(view[i].Channel());
            if (id < 0)
                continue;

            GenTextureIfNeed(id);

            presentTexture(id, view[i]);
            
            GLHandle.Indices.clear();
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, GLHandle.Indices.capacity(), GLES20.GL_UNSIGNED_BYTE, GLHandle.Indices);
        }
        
        if (mHandle.osd != null) {
//            Log.i(TAG, "vw= " + mViewPortWidth + "vh= " + mViewPortHeight
//                + ", x= " + view[i].X() + ", y= " + view[i].Y()
//                + ", ow= " + mHandle.osd.size.width + ", oh= " + mHandle.osd.size.height);
            GLES20.glEnable(GLES20.GL_TEXTURE_2D);

            FloatBuffer osdVertices = createOSDVertex(mViewPortWidth, mViewPortHeight, 
                view[i].X(), view[i].Y(), mHandle.osd.size.getWidth(),  mHandle.osd.size.getHeight());
            
            GenTextureIfNeed();
            presentOSD(osdVertices);
            
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, GLHandle.osd_Indices.capacity(), GLES20.GL_UNSIGNED_BYTE, GLHandle.osd_Indices);
        }
        
        GLES20.glDisable(GLES20.GL_TEXTURE_2D);
    }
    
    protected void presentOSD(FloatBuffer surface) {
        
        GLES20.glUseProgram(mHandle.osd_programHandle);

        // Vertex Arrays
        surface.position(0);
        GLES20.glVertexAttribPointer(mHandle.osd_positionSlot, 3, GLES20.GL_FLOAT, false, 9 * BYTE_PER_FLOAT, surface);
        surface.position(3);
        GLES20.glVertexAttribPointer(mHandle.osd_colorSlot,    4, GLES20.GL_FLOAT, false, 9 * BYTE_PER_FLOAT, surface);
        surface.position(7);
        GLES20.glVertexAttribPointer(mHandle.osd_texCoordSlot, 2, GLES20.GL_FLOAT, false, 9 * BYTE_PER_FLOAT, surface);
        
        byte[] data = mHandle.osd.osdBits.array();
        ByteBuffer dataBuffer = ByteBuffer.wrap(data);
        dataBuffer.order(ByteOrder.nativeOrder());
        dataBuffer.position(0);
        
        int tW = mHandle.osd.texBox.size.getWidth();
        int tH = mHandle.osd.texBox.size.getHeight();
        
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mHandle.osd.texBox.texture[0]);

        if (mHandle.osd.shouldUpdate) {

            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, tW, tH, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, dataBuffer);        
        }
        
        GLES20.glUniform1i(mHandle.textureUniformOSD, 0);
        
        mHandle.osd.shouldUpdate = false;
    }
       
    protected void presentTexture(int chid, View view) {

        GLES20.glUseProgram(mHandle.programHandle);
        
        FloatBuffer surface;

        // Vertex Arrays
        if (!mGlView.isZoomable())
        {
            surface = createVertex(chid, mViewPortWidth, mViewPortHeight, 
                    view.X(), view.Y(), view.Width(), view.Height());
        }
        else
        {
            Size zoomDimension  = mGlView.zoomDimension();
            RectF zoomView      = mGlView.zoomView();
            float width  = zoomDimension.getWidth() * zoomDimension.getWidth() / zoomView.width();
            float height = zoomDimension.getHeight() * zoomDimension.getHeight() / zoomView.height();
            float x = -width * zoomView.left / zoomDimension.getWidth();
            float y = -height* zoomView.top / zoomDimension.getHeight();
            
            surface = createVertex(chid, mViewPortWidth, mViewPortHeight, (int)x, (int)y, (int)width, (int)height);
        }

        surface.position(0);
        GLES20.glVertexAttribPointer(mHandle.positionSlot, 3, GLES20.GL_FLOAT, false, 9 * BYTE_PER_FLOAT, surface);
        surface.position(3);
        GLES20.glVertexAttribPointer(mHandle.colorSlot,    4, GLES20.GL_FLOAT, false, 9 * BYTE_PER_FLOAT, surface);
        surface.position(7);
        GLES20.glVertexAttribPointer(mHandle.texCoordSlot, 2, GLES20.GL_FLOAT, false, 9 * BYTE_PER_FLOAT, surface);

        ////////////////////////////////////////////////////////////////////////////////////////////
        
        
        GLHandle.GLVideo video = mHandle.video.get(chid);
        for (int i = 0; i < video.texBox.size(); i++) {

            byte[] data = video.videoBits.get(i);
            ByteBuffer dataBuffer = ByteBuffer.wrap(data);
            dataBuffer.order(ByteOrder.nativeOrder());
            dataBuffer.position(0);
            
            GLHandle.TextureBox textureBox = video.texBox.get(i);
            int tW = textureBox.size.getWidth();
            int tH = textureBox.size.getHeight();
            
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0 + i);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureBox.texture[0]);
            
            if (video.shouldUpdate)
                GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_LUMINANCE, tW, tH, 0, GLES20.GL_LUMINANCE, GLES20.GL_UNSIGNED_BYTE, dataBuffer);

            if (i == 0)
                GLES20.glUniform1i(mHandle.textureUniformY, 0);
            else if (i == 1)
                GLES20.glUniform1i(mHandle.textureUniformU, 1);
            else if (i == 2)
                GLES20.glUniform1i(mHandle.textureUniformV, 2);

        }
        
        video.shouldUpdate = false;
    }
       
    protected void setResolution(int x, int y, int width, int height) {

        mLock.lock();
        
        SetViewPort(x, y, width, height);
        reInitalize();
        mReady = true;
        mLock.unlock();
    }

    protected void reInitalize() {
        
        if (mHandle != null) {
        
            mHandle.release();
            mHandle = null;
        }
        mHandle = new GLHandle();

        initialize();
    }
    
    protected void initialize() {

        try {
            
            compileShaders();
            
        } catch (Exception e) {
            
            e.printStackTrace();
        }

        ////setupVBOs();
    }

    protected void flush() {
        
        mLock.lock();
        if (mHandle == null)
        {
            mLock.unlock();
            return;
        }
        mHandle.video.clear();
        mLock.unlock();
    }
    
    protected void SetViewPort(int x, int y, int width, int height) {
    
        mViewPortX      = x;
        mViewPortY      = y;
        mViewPortWidth  = width;
        mViewPortHeight = height;
        //Log.i(TAG, "viewport x=" + x + ", y=" + y + ", w=" + width + ", h=" + height);

    }
    
    protected boolean InitTexture(int width, int height, GLHandle.TextureBox textureBox) {
        
        final int texOption[] = { 16, 32, 64, 128, 256, 512, 1024, 2048, 4096 };
        int tWidth = 0, tHeight = 0;
        
        for (int i = 0; i < texOption.length; i++)
        {
            if (texOption[i] >= width)
            {
                tWidth = texOption[i];
                break;
            }
        }
        
        for (int i = 0; i < texOption.length; i++)
        {
            if (texOption[i] >= height)
            {
                tHeight = texOption[i];
                break;
            }
        }
        
        textureBox.size.setWidth(tWidth);
        textureBox.size.setHeight(tHeight);

        return true;
    }

    protected void GenTextureIfNeed() {
        
        if (mHandle.osd.shouldGenTexture) {
            
            GLES20.glGenTextures(1, mHandle.osd.texBox.texture, 0); 
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mHandle.osd.texBox.texture[0]);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            mHandle.osd.shouldGenTexture = false;
        }
            
    }
    
    protected void GenTextureIfNeed(int chid) {
        
        GLHandle.GLVideo video = mHandle.video.get(chid);
        if (video.shouldGenTexture) {

            for (int i = 0; i < video.texBox.size(); i++) {
                
                GLHandle.TextureBox texture = video.texBox.get(i);
                GLES20.glGenTextures(1, texture.texture, 0); 
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture.texture[0]);
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            }
            video.shouldGenTexture = false;
        }
    }
    
    protected int compileShader(String shader, int shaderType) throws Exception {
        
        int handle = GLES20.glCreateShader(shaderType);
        if (handle == 0)
            throw new Exception("glCreateShader null");

        GLES20.glShaderSource(handle, shader);
        GLES20.glCompileShader(handle);
        
        int[] compileStatus = new int[1];
        GLES20.glGetShaderiv(handle, GLES20.GL_COMPILE_STATUS, compileStatus, 0);
        
        if(compileStatus[0] == GLES20.GL_FALSE) {
            Log.e(TAG, "Error compiling shader: " + GLES20.glGetShaderInfoLog(handle));
            GLES20.glDeleteShader(handle);
            handle = 0;
            throw new Exception("glGetShaderiv null");
        }
        
        return handle;
    }
    
    protected void linkProgram(int handle, int vertexShaderHandle, int fragmentShaderHandle) throws Exception {
        
        GLES20.glAttachShader(handle, vertexShaderHandle);
        GLES20.glAttachShader(handle, fragmentShaderHandle);
        GLES20.glLinkProgram(handle);
        
        int[] linkStatus = new int[1];
        
        GLES20.glGetProgramiv(handle, GLES20.GL_LINK_STATUS, linkStatus, 0);
        
        if (linkStatus[0] == GLES20.GL_FALSE) {
        
            Log.e(TAG, GLES20.glGetProgramInfoLog(handle));
             
            GLES20.glDeleteProgram(handle);
            throw new RuntimeException("failed to link program");
        }
    }

    protected void compileShaders() throws Exception {
        
        final String osdVertexGLSL = 
                "attribute vec4 Position;"
              + "attribute vec4 SourceColor;"
              + "attribute vec2 TexCoordIn;"
              + "varying   vec2 TexCoordOut;"
              + "varying   vec4 DestinationColor;"
              + "void main(void) "
              + "{"
              + "DestinationColor = SourceColor;"
              + "gl_Position = DestinationColor * Position;"
              + "TexCoordOut = TexCoordIn;"
              + "}";
        
        final String osdFragmentGLSL =
                "varying mediump vec4 DestinationColor;"
              + "varying mediump vec2 TexCoordOut;"
              + "uniform sampler2D TextureOSD;"
              + "void main(void)"
              + "{"
              + "gl_FragColor = DestinationColor * texture2D(TextureOSD, TexCoordOut);"
              + "}";
        
        final String vertexGLSL =
                "attribute vec4 Position;"
              + "attribute vec4 SourceColor;"
              + "attribute vec2 TexCoordIn;"
              + "uniform   mat3 ScaleMat;"
              + "uniform   vec4 TranslateMat;"
              + "uniform   vec4 ScaleAjustShiftMat;"
              + "varying   vec2 TexCoordOut;"
              + "varying   vec4 DestinationColor;"
              + "void main(void) "
              + "{"
              + "DestinationColor = SourceColor;"
              + "gl_Position = DestinationColor * Position;"
              + "TexCoordOut = TexCoordIn;"
              + "}";
        
        final String fragmentGLSL =
                "varying mediump vec4 DestinationColor;"
              + "varying mediump vec2 TexCoordOut;"
              + "uniform sampler2D TextureY;"
              + "uniform sampler2D TextureU;"
              + "uniform sampler2D TextureV;"
              + "const mediump vec3 delYuv     = vec3(-16.0/255.0 , -128.0/255.0 , -128.0/255.0);"
              + "const mediump vec3 matYUVRGB1 = vec3(1.164,  2.018 ,   0.0   );"
              + "const mediump vec3 matYUVRGB2 = vec3(1.164, -0.391 , -0.813  );"
              + "const mediump vec3 matYUVRGB3 = vec3(1.164,    0.0 ,  1.596  );"
              + "void main(void)"
              + "{"
              + "mediump vec3 yuvColor;"
              + "mediump vec2 texcoord;"
              + "texcoord = TexCoordOut * 1.0;"
              + "yuvColor.x = texture2D( TextureY, TexCoordOut ).x;"
              + "yuvColor.y = texture2D( TextureV, texcoord ).x;"
              + "yuvColor.z = texture2D( TextureU, texcoord ).x;"
              + "yuvColor += delYuv;"
              + "mediump vec4 rgbColor;"
              + "rgbColor.x = dot(yuvColor,matYUVRGB1);"
              + "rgbColor.y = dot(yuvColor,matYUVRGB2);"
              + "rgbColor.z = dot(yuvColor,matYUVRGB3);"
              + "rgbColor.w = 1.0;"
              + "gl_FragColor = rgbColor;"
              + "}";
        
        
        // YUV
        int vertexShaderHandle   = compileShader(vertexGLSL, GLES20.GL_VERTEX_SHADER);
        int fragmentShaderHandle = compileShader(fragmentGLSL, GLES20.GL_FRAGMENT_SHADER);
        
        
        mHandle.programHandle = GLES20.glCreateProgram();
        if (mHandle.programHandle == GLES20.GL_FALSE) {
            
             throw new Exception("glCreateProgram null");
        }
        
        linkProgram(mHandle.programHandle, vertexShaderHandle, fragmentShaderHandle);
        GLES20.glUseProgram(mHandle.programHandle);

        mHandle.positionSlot = GLES20.glGetAttribLocation(mHandle.programHandle, "Position");
        mHandle.colorSlot    = GLES20.glGetAttribLocation(mHandle.programHandle, "SourceColor");
        mHandle.texCoordSlot = GLES20.glGetAttribLocation(mHandle.programHandle, "TexCoordIn");
        
        GLES20.glEnableVertexAttribArray(mHandle.positionSlot);
        GLES20.glEnableVertexAttribArray(mHandle.colorSlot);
        GLES20.glEnableVertexAttribArray(mHandle.texCoordSlot);

        mHandle.scaleMat     = GLES20.glGetUniformLocation(mHandle.programHandle, "ScaleMat");
        mHandle.scaleAjustShiftMat     = GLES20.glGetUniformLocation(mHandle.programHandle, "ScaleAjustShiftMat");
        mHandle.translateMat = GLES20.glGetUniformLocation(mHandle.programHandle, "TranslateMat");
        
        mHandle.textureUniformY = GLES20.glGetUniformLocation(mHandle.programHandle, "TextureY");
        mHandle.textureUniformU = GLES20.glGetUniformLocation(mHandle.programHandle, "TextureU");
        mHandle.textureUniformV = GLES20.glGetUniformLocation(mHandle.programHandle, "TextureV");
        
        ///////////////////////////////////////////////////////////////////

        int osdVertexShaderHandle   = compileShader(osdVertexGLSL, GLES20.GL_VERTEX_SHADER);
        int osdFragmentShaderHandle = compileShader(osdFragmentGLSL, GLES20.GL_FRAGMENT_SHADER);
        
        mHandle.osd_programHandle  = GLES20.glCreateProgram();
        if (mHandle.osd_programHandle == GLES20.GL_FALSE) {
            
             throw new Exception("glCreateProgram null");
        }
        
        linkProgram(mHandle.osd_programHandle, osdVertexShaderHandle, osdFragmentShaderHandle);
        
        mHandle.osd_positionSlot  = GLES20.glGetAttribLocation(mHandle.osd_programHandle, "Position");
        mHandle.osd_colorSlot     = GLES20.glGetAttribLocation(mHandle.osd_programHandle, "SourceColor");
        mHandle.osd_texCoordSlot  = GLES20.glGetAttribLocation(mHandle.osd_programHandle, "TexCoordIn");
        
        GLES20.glEnableVertexAttribArray(mHandle.osd_positionSlot);
        GLES20.glEnableVertexAttribArray(mHandle.osd_colorSlot);
        GLES20.glEnableVertexAttribArray(mHandle.osd_texCoordSlot);
        
        mHandle.textureUniformOSD = GLES20.glGetUniformLocation(mHandle.osd_programHandle, "TextureOSD");
    }

    protected FloatBuffer createVertex(int chid, float presentWidth, float presentHeight,  int x, int y, int width, int height) {
        
        float l = -1.0f + x * 2.0f / presentWidth;
        float t =  1.0f - y * 2.0f / presentHeight;
        float r = -1.0f + (float)(x + width)  * 2.0f / presentWidth;
        float b =  1.0f - (float)(y + height) * 2.0f / presentHeight;

        GLHandle.GLVideo video = mHandle.video.get(chid);
        GLHandle.TextureBox texture = video.texBox.get(0);
        float tl = 0.0f;
        float tr = 1.0f * (float) video.size.getWidth()  / (float) texture.size.getWidth();
        float tt = 1.0f * (float) video.size.getHeight() / (float) texture.size.getHeight();
        float tb = 0.0f;

        float[] vertex = {  r,    b,    0.0f,        // Position
                            1.0f, 1.0f, 1.0f, 1.0f,  // Color
                            tr,   tt,                // texCoords
                            
                            r,    t,    0.0f, 
                            1.0f, 1.0f, 1.0f, 1.0f, 
                            tr, tb, 
                            
                            l,    t,    0.0f, 
                            1.0f, 1.0f, 1.0f, 1.0f, 
                            tl,   tb,
                            
                            l,    b,    0.0f, 
                            1.0f, 1.0f, 1.0f, 1.0f, 
                            tl,   tt };

        FloatBuffer fb = ByteBuffer.allocateDirect(vertex.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        fb.put(vertex);
        fb.position(0);
        
        return fb;
    }
    
    protected FloatBuffer createOSDVertex(int presentWidth, int presentHeight, int x, int y, int width, int height) {
        
        float l = -1.0f + (float) x * 2.0f / (float) presentWidth;
        float t =  1.0f - (float) y * 2.0f / (float) presentHeight;
        float r = -1.0f + (float) (x + width)  * 2.0f / (float) presentWidth;
        float b =  1.0f - (float) (y + height) * 2.0f / (float) presentHeight;

        float tl = 0.0f;
        float tr = 1.0f * (float) mHandle.osd.size.getWidth()  / (float) mHandle.osd.texBox.size.getWidth();
        float tt = 1.0f * (float) mHandle.osd.size.getHeight() / (float) mHandle.osd.texBox.size.getHeight();
        float tb = 0.0f;
        
        // length: 32
        float[] vertex = {  r,    b,    0.0f, 
                            1.0f, 1.0f, 1.0f, 1.0f, 
                            tr,   tt,
                            
                            r,    t,    0.0f, 
                            1.0f, 1.0f, 1.0f, 1.0f, 
                            tr,   tb, 
                            
                            l,    t,    0.0f, 
                            1.0f, 1.0f, 1.0f, 1.0f, 
                            tl,   tb,
                            
                            l,    b,    0.0f, 
                            1.0f, 1.0f, 1.0f, 1.0f, 
                            tl,   tt };

        ByteBuffer surface = ByteBuffer.allocateDirect(vertex.length * 4);
        surface.order(ByteOrder.nativeOrder());
        
        FloatBuffer fb = surface.asFloatBuffer();
        fb.put(vertex);
        
        fb.position(0);
        return fb;
    }
    
    public int getViewPortX() {
        
        return mViewPortX;
    }
    
    public int getViewPortY() {
        
        return mViewPortY;
    }
    
    public int getViewPortWidth() {
        
        return mViewPortWidth;
    }
    
    public int ViewPortHeight() {
        
        return mViewPortHeight;
    }
    
    ////////////////////
    ////////////////////
    public native void nativeInit(boolean isNeedDrawOutside);
    @Override
    public native void nativeRelease();

    public native void nativeOnResume();
    public native void nativeOnPause();
    
  
    public native void nativeSetSurface(Surface surface, int x, int y, int width, int height);
    public native void nativeRequestRender();
    public native boolean nativeSwapBuffers();
    public native ByteBuffer allocNativeByteBuffer(long size);
    public native void freeNativeByteBuffer(ByteBuffer byteBuffer);
    public native long getRender();
    public native void setVisual(int id, Visual jVisual, ZoomState jZoomState, boolean isZoomable);
    public native void setZoomState(ZoomState jZoomState);
    public native void renderFrame();
    public native void testCompileShaders(int width, int height);
    public native void testUpdate();
    public native void takeSnapshot();

    public void requestRender() {
        nativeRequestRender();
    }
    /*Andi001+ S change snapshot flag*/
    public void DoSnapShot(ICatchScreenshotConfig config){
//    	m_bDoSnapshot = true;
    	m_screenshotConf = config;
        takeSnapshot();

    }
    /*Andi001+ E change snapshot flag*/
}

