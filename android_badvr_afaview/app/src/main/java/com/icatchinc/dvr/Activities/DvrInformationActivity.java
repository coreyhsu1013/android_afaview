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

import com.icatchinc.dvr.Adapters.DvrInformationAdapter;
import com.icatchinc.dvr.DvrSecretManager;
import com.icatchinc.dvr.R;

import java.util.ArrayList;

import remotedvr.swiftconnection.dvr.DVRApplication;

public class DvrInformationActivity extends BaseActivity implements View.OnClickListener {
    private ArrayList<String> mDvrInformationTitles = new ArrayList<>();
    private ArrayList<String> mDvrInformationData = new ArrayList<>();

    RecyclerView dvr_information_rv;
    DvrInformationAdapter mDvrInformationAdapter;
    private TextView mPushEmailTv;
    private String mPushEmailAddress = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dvr_information);
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app.m_bConnected) {
            this.mDvrInformationTitles.add(this.getString(R.string.ID_LABEL_VERSION));
            this.mDvrInformationData.add(app.getPeer().getVersion());
            this.mDvrInformationTitles.add(this.getString(R.string.ID_LABEL_UUID));
            this.mDvrInformationData.add(app.getPeer().getDeviceUUID());
            this.mDvrInformationTitles.add(this.getString(R.string.ID_LABEL_TOTAL_CH));
            this.mDvrInformationData.add(String.valueOf(app.getPeer().getChannels().length));
            this.mDvrInformationTitles.add(this.getString(R.string.ID_LABEL_TOTAL_RELAY));
            this.mDvrInformationData.add(String.valueOf(app.getPeer().getRelays().length));
        }
        this.initUI();
        this.initPushEmail(app);
    }

    private void initUI() {
        this.dvr_information_rv = this.findViewById(R.id.dvr_information_rv);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        this.dvr_information_rv.setLayoutManager(layoutManager);
        this.mDvrInformationAdapter = new DvrInformationAdapter(this, this.mDvrInformationTitles, this.mDvrInformationData);
        this.dvr_information_rv.setAdapter(this.mDvrInformationAdapter);
    }

    private void initPushEmail(DVRApplication app) {
        mPushEmailTv = findViewById(R.id.push_email_address_tv);
        Button copyBtn = findViewById(R.id.push_email_copy_btn);
        String uuid = app.m_bConnected ? app.getPeer().getDeviceUUID() : null;
        String host = app.getPreference().getHost();
        String port = app.getPreference().getPort();
        mPushEmailAddress = DvrSecretManager.buildEmailAddress(this, uuid, host, port);
        mPushEmailTv.setText(mPushEmailAddress);
        copyBtn.setOnClickListener(v -> copyAddressToClipboard());
    }

    private void copyAddressToClipboard() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("dvr push email", mPushEmailAddress));
            Toast.makeText(this, R.string.push_email_copied, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onClick(View view) {

    }
}
