package remotedvr.swiftconnection.dvr;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.yanzhenjie.zbar.camera.CameraPreview;
import com.yanzhenjie.zbar.camera.ScanCallback;

public abstract class ScanQRCodeActivity extends BaseActivity implements View.OnClickListener
{
    private static final String TAG = ScanQRCodeActivity.class.getSimpleName();

    private static final int REQUEST_CAMERA = 777;

    public abstract void initPreview(ScanCallback callback);

    public CameraPreview mPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        this.initPreview(callback);
        checkCameraPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            this.startScan();
        }
    }

    @Override
    protected void onPause() {
        // Must be called here, otherwise the camera should not be released properly.
        this.stopScan();
        super.onPause();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults)
    {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA)
        {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED)
            {
                this.startScan();
            }
        }
    }

    private void checkCameraPermission()
    {
        if(ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
        {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA))
            {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
            }
            else
            {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
            }
        }
        else
        {
//            startCamera();
        }
    }

    /**
     * Start camera.
     */
    private void startScan() {
        this.mPreview.start();
    }

    /**
     * Stop camera.
     */
    private void stopScan() {
        this.mPreview.stop();
    }

    public abstract void gotResult(String content);
    /**
     * Result.
     */
    private ScanCallback callback = new ScanCallback() {
        @Override
        public void onScanResult(String content) {
            Log.e(TAG, "QR code str : " + content);

            mPreview.stop();
            ScanQRCodeActivity.this.gotResult(content);
        }
    };
}
