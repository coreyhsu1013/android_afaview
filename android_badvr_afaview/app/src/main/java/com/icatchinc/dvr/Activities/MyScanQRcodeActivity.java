package com.icatchinc.dvr.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.R;
import com.yanzhenjie.zbar.camera.ScanCallback;

import remotedvr.swiftconnection.dvr.ScanQRCodeActivity;
import remotedvr.swiftconnection.widget.ViewfinderView;

public class MyScanQRcodeActivity extends ScanQRCodeActivity {
    private ViewfinderView viewfinderView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_scan_qrcode);
        viewfinderView = this.findViewById(R.id.viewfinder_view);
        viewfinderView.setContext(this);

        super.onCreate(savedInstanceState);
    }

    @Override
    public void initPreview(ScanCallback callback) {
        super.mPreview = this.findViewById(R.id.capture_preview);
        super.mPreview.setScanCallback(callback);
    }

    @Override
    public void gotResult(String content) {
        setResult(RESULT_OK, new Intent().putExtra(Meta.GOT_QRCODE_RESULT_KEY, content));
        this.finish();
    }

    @Override
    public void onClick(View view) {

    }
}
