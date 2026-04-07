package com.icatchinc.dvr.Activities;

import android.os.Bundle;
import android.os.Message;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Adapters.HistoryAdapter;
import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.R;

import java.util.Objects;

import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.dvr.DVRApplication;

public class HistoryActivity extends BaseActivity implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    TextView back_tv;
    TextView delete_all_tv;
    TextView connection_tv;
    RecyclerView history_rv;
    Switch notification_control_switch;

    private HistoryAdapter mHistoryAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        this.initUI();
    }

    private void initUI() {
        this.back_tv = this.findViewById(R.id.back_tv);
        this.back_tv.setOnClickListener(this);
        this.delete_all_tv = this.findViewById(R.id.delete_all_tv);
        this.delete_all_tv.setOnClickListener(this);
        this.connection_tv = this.findViewById(R.id.connection_tv);
        this.connection_tv.setOnClickListener(this);
        this.notification_control_switch = this.findViewById(R.id.notification_control_switch);
        this.notification_control_switch.setOnCheckedChangeListener(this);
        this.notification_control_switch.setChecked(getIntent().getBooleanExtra(Meta.IS_PUSH_NOTIFICATION_REGISTERED_KEY, false));

        this.history_rv = this.findViewById(R.id.history_rv);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        this.history_rv.setLayoutManager(layoutManager);
        this.mHistoryAdapter = new HistoryAdapter( this, this);
        this.history_rv.setAdapter(this.mHistoryAdapter);
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(this, DividerItemDecoration.VERTICAL);
        dividerItemDecoration.setDrawable(Objects.requireNonNull(this.getDrawable(R.drawable.drawable_dvr_divider_item_decoration)));
        this.history_rv.addItemDecoration(dividerItemDecoration);
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.back_tv:
                this.finish();
                break;
            case R.id.delete_all_tv:
                break;
            case R.id.connection_tv:
                break;
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
        switch (compoundButton.getId()) {
            case R.id.notification_control_switch:
                DVRApplication mApp = (DVRApplication) this.getApplication();
                if (mApp == null || !mApp.m_bConnected) {
                    return;
                }

                Message msg = Message.obtain();
                msg.what = Event.PEER_NOTIFICATION_ENABLE;
                msg.obj = Boolean.valueOf(b);
                mApp.getEvent().sendMessage(msg);
                break;
        }
    }
}
