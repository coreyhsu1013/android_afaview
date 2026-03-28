package remotedvr.swiftconnection.Native;

import android.graphics.Color;
import android.graphics.Rect;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;

import remotedvr.swiftconnection.Type.Size;
import remotedvr.swiftconnection.NativeGLRender;
import remotedvr.swiftconnection.View;
import remotedvr.swiftconnection.Visual;


public class SimpleVisualDrawing {

    public static final String TAG = "__SimpleVisualDrawing__";
    
    private int mColor = Color.WHITE;
    
    public boolean draw(NativeGLRender render, Visual visual) {
        
        if (render == null || visual == null)
            return false;

        Size size = new Size(visual.Width(), visual.Height());
        
        int[] stride = new int[1];
        ByteBuffer buffer = render.beginDrawing(size.getWidth(), size.getHeight(), stride);
        if (buffer == null)
            return false;

        Arrays.fill(buffer.array(), (byte) 0);
        buffer.clear();
        
        int strideValue = stride[0] / 4;
        
        View[] view = visual.Views();
        
        drawView(buffer, visual.X() - visual.X(), visual.Y() - visual.Y(), visual.Width(), visual.Height(), strideValue, mColor);
        
        if (view.length > 1) {
            
            for (int i = 0; i < view.length; i++) {
    
                drawView(buffer, view[i].X() - visual.X(), view[i].Y() - visual.Y(), view[i].Width(), view[i].Height(), strideValue, mColor);
                buffer.clear();
            }
        }

        render.endDrawing();
        return true;
    }

    private void drawView(ByteBuffer buffer, int x, int y, int w, int h, int stride, int color) {

        Rect margin = new Rect(2, 2, 2, 2);

        for (int i = 0; i < margin.top; i++)
            drawHorizontalLine(buffer, x, y + i, stride, w, color);
        
        for (int i = 0; i < margin.bottom; i++)
            drawHorizontalLine(buffer, x, y + h - 1 - i, stride, w, color);
        
        for (int i = 0; i < margin.left; i++)
            drawVerticalLine(buffer, x + i, y, stride, h, color);
        
        for (int i = 0; i < margin.right; i++)
            drawVerticalLine(buffer, x + w - 1 - i, y, stride, h, color);
    }
    
    private void drawHorizontalLine(ByteBuffer buffer, int x, int y, int stride, int width, int color) {

        int index = x + y * stride;
        
        IntBuffer _buffer = buffer.asIntBuffer();
        for (int i = 0; i < width; i++) {

           _buffer.put(index+i, color);
        }
    }
    
    private void drawVerticalLine(ByteBuffer buffer, int x, int y, int stride, int height, int color) {

        int index = x + y * stride;
        
        IntBuffer _buffer = buffer.asIntBuffer();
        for (int i = 0; i < height; i++) {
            
            _buffer.put(index, color);
            index += stride;
        }
    }
    
    public int getColor() {
        
        return mColor;
    }
    
    public void setColor(int color) {
        
        mColor = color;
    }

    
}
