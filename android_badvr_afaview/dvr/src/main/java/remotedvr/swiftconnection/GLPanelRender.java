package remotedvr.swiftconnection;

import android.graphics.PointF;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.util.Log;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.concurrent.locks.ReentrantLock;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import remotedvr.swiftconnection.Native.LibMedia.VideoPixelFormat;


public class GLPanelRender implements GLSurfaceView.Renderer {

    public static final String TAG= "__GLPanelRender__";
    
    public final int BYTE_PER_FLOAT = 4;

    GLPanel mGlView;

    ReentrantLock mLock = new ReentrantLock();
    
    GLHandle mHandle = null;
    
    int mViewPortX      = 0;
    int mViewPortY      = 0;
    int mViewPortWidth  = 0;
    int mViewPortHeight = 0;

    float mZoom = 1.0f;
    PointF mZoomAjustShiftVector = new PointF();
    PointF mPrevZoomCenter = new PointF();
    PointF mTouchCenter = new PointF();
    PointF mShift = new PointF();
    
    /////////////////////////////////////////
    
    int i = 0;
    long time = 0;


    GLPanelRender(GLPanel view) {
        super();
        mGlView = view;
    }


    @Override
    public void onDrawFrame(GL10 gl) {

        update();
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        
        //Log.i(TAG, "onSurfaceCreated");
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {

        // Log.i(TAG, "onSurfaceChanged, w=" + width + ", h=" + height);

        /////////////////////////////
        int w;
        int h;
        int x;
        int y;
        if (mGlView.getWidth() < mGlView.getHeight()) // portraint
        {
            w = mGlView.getWidth();
            h = mGlView.getWidth() * 3 / 4;
            x = 0;
            y = (mGlView.getHeight() - h) / 2;
        }
        else // landscape
        {
            w = mGlView.getWidth();
            h = mGlView.getHeight();
            x = 0;
            y = 0;
        }
        SetViewPort(x, y, w, h);
        ////////////////////////////////
        
        setResolution(width, height);
    }
    
    protected ByteBuffer beginDrawing(int width, int height, int stride[]) {
        
        mLock.lock();
        
        Visuals visuals = mGlView.getVisuals();
        if (visuals == null) {
        
            Log.i(TAG, "visuals is null");
            mLock.unlock();
            return null;
        }
        
        if (mHandle == null) {
            
            Log.i(TAG, "handle is null");
            mLock.unlock();
            return null;
        }
        
        GLHandle.GLOSD osd = mHandle.osd;

        if (osd == null || (osd.size.getWidth() != width || osd.size.getHeight() != height)) {
            
            osd = null;
            osd = mHandle.new GLOSD();
            
            mHandle.osd = osd;
            
            osd.size.setWidth(width);
            osd.size.setHeight(height);
            
            GLHandle.TextureBox textureBox = mHandle.new TextureBox();
            InitTexture(width, height, textureBox);
            
            textureBox.stride = textureBox.size.getWidth() * 4;
            osd.texBox        = textureBox;
            osd.osdBits       = ByteBuffer.allocate(osd.texBox.stride * osd.texBox.size.getHeight());
        }
        
        stride[0] = osd.texBox.stride;
        osd.shouldUpdate = true;
        
        if (osd.osdBits.capacity() == 0) {
         
            endDrawing();
            return null;
        }
        
        return  osd.osdBits;
    }
    
    protected void endDrawing() {
        try {
            mLock.unlock();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    protected boolean beginVideo(int id, int width, int height, int format, byte[][] plane, int stride[]) {
        
        mLock.lock();

        Visuals visuals = mGlView.getVisuals();
        if (visuals == null) {
        
            Log.i(TAG, "visuals is null");
            mLock.unlock();
            return false;
        }

        if (mHandle == null) {
        
            Log.i(TAG, "handle is null");
            mLock.unlock();
            return false;
        }
        
        GLHandle.GLVideo video = null;
        int index = mHandle.FindVideo(id);
        if (index >= 0)
            video = mHandle.video.get(index);

        if (video == null || video.format != format || video.size.getWidth() != width || video.size.getHeight() != height  || video.texBox.size() == 0)
        {
            if (video != null)
            {
                video.release();
                video = null;
//                System.gc();
            }
            
            video = mHandle.new GLVideo();
            if (index >= 0)
            {
                if (mHandle.video.size() == 0)
                    mHandle.video.add(video);
                else
                    mHandle.video.set(index, video);
            }
            else {
                
                mHandle.video.add(video);
            }    
            video.id          = id;
            video.format      = format;
            video.size.setWidth(width);
            video.size.setHeight(height);

            switch (format) 
            {           
                case VideoPixelFormat.VideoPixelFormat_I420:
                {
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
                        GLHandle.TextureBox textureBox = video.texBox.get(i);
                        video.videoBits.add(new byte[textureBox.stride * textureBox.size.getHeight()]);
                        plane[i]  = video.videoBits.get(i);
                        stride[i] = textureBox.stride;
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
    
    protected void setupVBOs() {

        // VBO
        GLES20.glGenBuffers(3, mHandle.vertexBuffer, 0);

        // IBO
        GLES20.glGenBuffers(1, mHandle.indexBuffer, 0);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, mHandle.indexBuffer[0]);
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, GLHandle.Indices.capacity(), GLHandle.Indices, GLES20.GL_STATIC_DRAW);

        // VBO_OSD
        GLES20.glGenBuffers(1, mHandle.osd_vertexBuffer, 0);
        
        // IBO_OSD
        GLES20.glGenBuffers(1, mHandle.osd_indexBuffer, 0);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, mHandle.osd_indexBuffer[0]);
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, GLHandle.osd_Indices.capacity(), GLHandle.osd_Indices, GLES20.GL_STATIC_DRAW);
    }
    
    
    protected void update() {

        mLock.lock();
        _update();
        GLES20.glDisable(GLES20.GL_TEXTURE_2D);
        mLock.unlock();
    }
    
    protected void _update() {

        // Clear
        float red   = 0.0f;
        float green = 0.0f;
        float blue  = 0.0f;
        float alpha = 1.0f;
        
        
        GLES20.glClearColor(red, green, blue, alpha);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        GLES20.glViewport(mViewPortX, mViewPortY, mViewPortWidth, mViewPortHeight);
        
        GLES20.glEnable(GLES20.GL_TEXTURE_2D);

        //////////////////////////////////////
        Visuals visuals = mGlView.getVisuals();
        if (visuals == null) {
        
            Log.i(TAG, "visuals is null");
            return;
        }
        
        View[] view = visuals.getView();
        if (view == null) {
        
            Log.i(TAG, "get no view");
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
          
            GLES20.glEnable(GLES20.GL_TEXTURE_2D);

            FloatBuffer osdVertices = createOSDVertex(mViewPortWidth, mViewPortHeight, 
                view[i].X(), view[i].Y(), mHandle.osd.size.getWidth(),  mHandle.osd.size.getHeight());
            
            GenTextureIfNeed();
            presentOSD(osdVertices);
            
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, GLHandle.osd_Indices.capacity(), GLES20.GL_UNSIGNED_BYTE, GLHandle.osd_Indices);
        }

    }
    
    protected void presentOSD(FloatBuffer surface) {
        
        GLES20.glUseProgram(mHandle.osd_programHandle);
        
        mHandle.osd_vertexBuffer[0] = 0;
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, mHandle.osd_vertexBuffer[0]);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, mHandle.osd_vertexBuffer[0]);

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
        
        mHandle.vertexBuffer[0] = 0;
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, mHandle.vertexBuffer[0]);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, mHandle.vertexBuffer[0]);

        FloatBuffer surface;

        // Vertex Arrays
        //Andi139- live zoomable
        //if (!mGlView.isZoomable())
        {
            surface = createVertex(chid, mViewPortWidth, mViewPortHeight, 
                    view.X(), view.Y(), view.Width(), view.Height());
        }
        /*else
        {
            Size zoomDimension  = mGlView.zoomDimension();
            RectF zoomView      = mGlView.zoomView();
            float width  = zoomDimension.width * zoomDimension.width / zoomView.width();
            float height = zoomDimension.height * zoomDimension.height / zoomView.height();
            float x = -width * zoomView.left / zoomDimension.width;
            float y = -height* zoomView.top / zoomDimension.height;
            
            surface = createVertex(chid, mViewPortWidth, mViewPortHeight, (int)x, (int)y, (int)width, (int)height);
        }*/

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
    
    
    
    protected void setResolution(int width, int height) {
        
        mLock.lock();
        reInitalize();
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
        mHandle.video.clear();
        mLock.unlock();
    }
    
    protected void SetViewPort(int x, int y, int width, int height) {
        
        mLock.lock();        
        mViewPortX      = x;
        mViewPortY      = y;
        mViewPortWidth  = width;
        mViewPortHeight = height;
        //Log.i(TAG, "viewport x=" + x + ", y=" + y + ", w=" + width + ", h=" + height);
        mLock.unlock();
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
            throw new Exception("glCreateShader null");;

        GLES20.glShaderSource(handle, shader);
        GLES20.glCompileShader(handle);
        
        int[] compileStatus = new int[1];
        GLES20.glGetShaderiv(handle, GLES20.GL_COMPILE_STATUS, compileStatus, 0);
        
        if(compileStatus[0] == GLES20.GL_FALSE) {
            
            GLES20.glDeleteShader(handle);
            handle = 0;
            throw new Exception("glCreateShader null");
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
              //+ "gl_Position = vec4(ScaleMat*(Position.xyz), 1.0) + ScaleAjustShiftMat + TranslateMat;"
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
        mHandle.textureUniformV = GLES20. glGetUniformLocation(mHandle.programHandle, "TextureV");
        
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
        float r = -1.0f + (x + width)  * 2.0f / presentWidth;
        float b =  1.0f - (y + height) * 2.0f / presentHeight;
        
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
}

