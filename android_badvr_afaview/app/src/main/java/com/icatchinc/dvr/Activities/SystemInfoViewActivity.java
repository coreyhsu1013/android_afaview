package com.icatchinc.dvr.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Message;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Adapters.SystemInfoAdapter;
import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.R;

import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.dvr.AppUtility;
import remotedvr.swiftconnection.dvr.DVRApplication;

public class SystemInfoViewActivity extends BaseActivity implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    boolean isEnabledPushNotification = false;
    boolean isEnabledHardwareAcceleration = false;

    RecyclerView system_info_rv;
    TextView back_tv;

    SystemInfoAdapter mSystemInfoAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_system_info_view);
        this.initUI();
    }

    private void initUI() {
        this.back_tv = this.findViewById(R.id.back_tv);
        this.back_tv.setOnClickListener(this);

        this.system_info_rv = this.findViewById(R.id.system_info_rv);

        if (this.getIntent() != null
                && this.getIntent().getBooleanExtra(Meta.IS_PUSH_NOTIFICATION_REGISTERED_KEY, false)) {
            this.isEnabledPushNotification = true;
        }

        this.isEnabledHardwareAcceleration = AppUtility.getBooleanForTryOpenHWdecoder(this);
        this.mSystemInfoAdapter = new SystemInfoAdapter(this, this, this, this.isEnabledPushNotification, this.isEnabledHardwareAcceleration);
        this.system_info_rv.setAdapter(this.mSystemInfoAdapter);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        this.system_info_rv.setLayoutManager(linearLayoutManager);
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.back_tv:
                this.finish();
                break;
            case R.id.item_system_info_rl:
                int row = (int) view.getTag();
                switch (row) {
                    case 1:
                        Intent intent = new Intent(this, SystemDetailInfoViewActivity.class);
                        this.startActivity(intent);
                        break;
                }
                break;
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
        switch (compoundButton.getId()) {
            case R.id.system_switch: {
                DVRApplication mApp = (DVRApplication) this.getApplication();
                int row = (int) compoundButton.getTag();
                switch (row) {
                    case 0: {
                        if (!AppUtility.getBooleanForNeedingFilterHardwareDecoding(this) && mApp.m_bConnected) {
                            Message msg = Message.obtain();
                            msg.what = Event.PEER_NOTIFICATION_ENABLE;
                            msg.obj = Boolean.valueOf(b);
                            mApp.getEvent().sendMessage(msg);
                        }
                        else if (!AppUtility.getBooleanForNeedingFilterHardwareDecoding(this) && !mApp.m_bConnected) {
                            AppUtility.saveBooleanForTryOpenHWdecoder(this, b);
                        }
                        else if (AppUtility.getBooleanForNeedingFilterHardwareDecoding(this) && mApp.m_bConnected) {
                            Message msg = Message.obtain();
                            msg.what = Event.PEER_NOTIFICATION_ENABLE;
                            msg.obj = Boolean.valueOf(b);
                            mApp.getEvent().sendMessage(msg);
                        }
                        break;
                    }

                    case 2: {
                        if (!AppUtility.getBooleanForNeedingFilterHardwareDecoding(this) && mApp.m_bConnected) {
                            AppUtility.saveBooleanForTryOpenHWdecoder(this, b);

                            if (mApp.m_bConnected) {
                                Message msg = Message.obtain();
                                msg.what = Event.PEERSTREAM_SET_HW;
                                mApp.getEvent().sendMessage(msg);
                            }
                        }
                        break;
                    }
                }

                break;
            }
        }
    }
}
