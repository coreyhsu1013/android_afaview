package com.icatchinc.dvr.Activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Adapters.SystemDetailInfoAdapter;
import com.icatchinc.dvr.DvrSecretManager;
import com.icatchinc.dvr.R;

import remotedvr.swiftconnection.dvr.DVRApplication;

public class SystemDetailInfoViewActivity extends BaseActivity implements View.OnClickListener{

    RecyclerView system_detail_info_rv;
    TextView back_tv;

    SystemDetailInfoAdapter mSystemDetailInfoAdapter;
    TextView mPushEmailTv;
    Button mPushEmailCopyBtn;
    String mPushEmailAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_system_detail_info_view);
        this.initUI();
    }

    private void initUI() {
        this.back_tv = this.findViewById(R.id.back_tv);
        this.back_tv.setOnClickListener(this);
        this.system_detail_info_rv = this.findViewById(R.id.system_detail_info_rv);
        this.mSystemDetailInfoAdapter = new SystemDetailInfoAdapter(this);
        this.system_detail_info_rv.setAdapter(this.mSystemDetailInfoAdapter);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        this.system_detail_info_rv.setLayoutManager(linearLayoutManager);

        this.mPushEmailTv = this.findViewById(R.id.push_email_address_tv);
        this.mPushEmailCopyBtn = this.findViewById(R.id.push_email_copy_btn);
        try {
            DVRApplication app = (DVRApplication) this.getApplication();
            String uuid = app.getPeer() != null ? app.getPeer().getDeviceUUID() : null;
            String host = app.getPreference() != null ? app.getPreference().getHost() : null;
            String port = app.getPreference() != null ? app.getPreference().getPort() : null;
            this.mPushEmailAddress = DvrSecretManager.buildEmailAddress(this, uuid, host, port);
        } catch (Throwable t) {
            this.mPushEmailAddress = null;
        }
        if (this.mPushEmailAddress != null && !this.mPushEmailAddress.isEmpty()) {
            this.mPushEmailTv.setText(this.mPushEmailAddress);
            this.mPushEmailCopyBtn.setOnClickListener(v -> copyAddressToClipboard());
        } else {
            this.mPushEmailTv.setText("-");
            this.mPushEmailCopyBtn.setEnabled(false);
        }
    }

    private void copyAddressToClipboard() {
        if (this.mPushEmailAddress == null || this.mPushEmailAddress.isEmpty()) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("dvr push email", this.mPushEmailAddress));
            Toast.makeText(this, R.string.push_email_copied, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.back_tv:
                this.finish();
                break;
        }
    }
}
