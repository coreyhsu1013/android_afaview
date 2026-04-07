package com.icatchinc.dvr.Activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.RelativeLayout;

import com.icatchinc.dvr.R;

import remotedvr.swiftconnection.dvr.DVRHosts;
import remotedvr.swiftconnection.remote.RemoteIR;
import remotedvr.swiftconnection.remote.RemoteIRActivity;

public class MyRemoteIRActivity extends RemoteIRActivity implements View.OnClickListener {
    ImageButton back_ib;
    View switch_to_key_key_view;
    View ptz_key_view;
    View switch_to_mouse_key_view;
    RelativeLayout main_rl;
    ImageButton one_key_ib;
    ImageButton two_key_ib;
    ImageButton three_key_ib;
    ImageButton four_key_ib;
    ImageButton five_key_ib;
    ImageButton six_key_ib;
    ImageButton seven_key_ib;
    ImageButton eight_key_ib;
    ImageButton nine_key_ib;
    ImageButton zero_key_ib;
    ImageButton ten_key_ib;
    ImageButton camera_switch_key_ib;
    ImageButton back_play_ib;
    ImageButton stop_play_ib;
    ImageButton pause_play_ib;
    ImageButton normal_play_ib;
    ImageButton fast_play_ib;
    ImageButton esc_key_ib;
    ImageButton enter_key_ib;
    RelativeLayout mouse_cursor_rl;

    private String host = null;
    private String port = null;
    private String user = null;
    private String password = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.host = getIntent().getStringExtra(DVRHosts.DVR.HOST);
        this.port = getIntent().getStringExtra(DVRHosts.DVR.PORT);
        this.user = getIntent().getStringExtra(DVRHosts.DVR.USER);
        this.password = getIntent().getStringExtra(DVRHosts.DVR.PASSWORD);

        if (getResources().getBoolean(R.bool.isOnCustomRemoteIR)) {
            setContentView(R.layout.activity_remote_ir);
            this.initUI();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

//        if (!Utilities.isAccessibilitySettingsOn(getApplicationContext())) {
//            Intent intent2 = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
//            intent2.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            startActivity(intent2);
//
//            Utilities.showOpeningACCToast(getApplicationContext());
//        }
    }

    private void initUI() {
        back_ib = this.findViewById(R.id.back_ib);
        back_ib.setOnClickListener(this);
        switch_to_key_key_view = this.findViewById(R.id.switch_to_key_key_view);
        switch_to_key_key_view.setOnClickListener(this);
        ptz_key_view = this.findViewById(R.id.ptz_key_view);
        ptz_key_view.setOnClickListener(this);
        switch_to_mouse_key_view = this.findViewById(R.id.switch_to_mouse_key_view);
        switch_to_mouse_key_view.setOnClickListener(this);
        main_rl = this.findViewById(R.id.main_rl);
        one_key_ib = this.findViewById(R.id.one_key_ib);
        one_key_ib.setOnClickListener(this);
        two_key_ib = this.findViewById(R.id.two_key_ib);
        two_key_ib.setOnClickListener(this);
        three_key_ib = this.findViewById(R.id.three_key_ib);
        three_key_ib.setOnClickListener(this);
        four_key_ib = this.findViewById(R.id.four_key_ib);
        four_key_ib.setOnClickListener(this);
        five_key_ib = this.findViewById(R.id.five_key_ib);
        five_key_ib.setOnClickListener(this);
        six_key_ib = this.findViewById(R.id.six_key_ib);
        six_key_ib.setOnClickListener(this);
        seven_key_ib = this.findViewById(R.id.seven_key_ib);
        seven_key_ib.setOnClickListener(this);
        eight_key_ib = this.findViewById(R.id.eight_key_ib);
        eight_key_ib.setOnClickListener(this);
        nine_key_ib = this.findViewById(R.id.nine_key_ib);
        nine_key_ib.setOnClickListener(this);
        zero_key_ib = this.findViewById(R.id.zero_key_ib);
        zero_key_ib.setOnClickListener(this);
        ten_key_ib = this.findViewById(R.id.ten_key_ib);
        ten_key_ib.setOnClickListener(this);
        camera_switch_key_ib = this.findViewById(R.id.camera_switch_key_ib);
        camera_switch_key_ib.setOnClickListener(this);
        back_play_ib = this.findViewById(R.id.back_play_ib);
        back_play_ib.setOnClickListener(this);
        stop_play_ib = this.findViewById(R.id.stop_play_ib);
        stop_play_ib.setOnClickListener(this);
        pause_play_ib = this.findViewById(R.id.pause_play_ib);
        pause_play_ib.setOnClickListener(this);
        normal_play_ib = this.findViewById(R.id.normal_play_ib);
        normal_play_ib.setOnClickListener(this);
        fast_play_ib = this.findViewById(R.id.fast_play_ib);
        fast_play_ib.setOnClickListener(this);
        esc_key_ib = this.findViewById(R.id.esc_key_ib);
        esc_key_ib.setOnClickListener(this);
        enter_key_ib = this.findViewById(R.id.enter_key_ib);
        enter_key_ib.setOnClickListener(this);
        mouse_cursor_rl = this.findViewById(R.id.mouse_cursor_rl);
    }

    @Override
    public RemoteIR initializeRemoteIR() {
        if (this.host != null && this.port != null
                && this.user != null && this.password != null) {
            String url = "http://" + this.host + ":" + this.port;
            return new RemoteIR(url, this.user, this.password);
        }
        else {
            return null;
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.back_ib:
                this.finish();
                break;

            case R.id.switch_to_key_key_view:
                if (this.main_rl != null && this.mouse_cursor_rl != null) {
                    this.main_rl.setVisibility(View.VISIBLE);
                    this.mouse_cursor_rl.setVisibility(View.INVISIBLE);
                }
                break;

            case R.id.ptz_key_view:
                break;

            case R.id.switch_to_mouse_key_view:
                if (this.main_rl != null && this.mouse_cursor_rl != null) {
                    this.main_rl.setVisibility(View.INVISIBLE);
                    this.mouse_cursor_rl.setVisibility(View.VISIBLE);
                }
                break;

            case R.id.one_key_ib:
                break;

            case R.id.two_key_ib:
                break;

            case R.id.three_key_ib:
                break;

            case R.id.four_key_ib:
                break;

            case R.id.five_key_ib:
                break;

            case R.id.six_key_ib:
                break;

            case R.id.seven_key_ib:
                break;

            case R.id.eight_key_ib:
                break;

            case R.id.nine_key_ib:
                break;

            case R.id.zero_key_ib:
                break;

            case R.id.ten_key_ib:
                break;

            case R.id.camera_switch_key_ib:
                break;

            case R.id.back_play_ib:
                break;

            case R.id.stop_play_ib:
                break;

            case R.id.pause_play_ib:
                break;

            case R.id.normal_play_ib:
                break;

            case R.id.fast_play_ib:
                break;

            case R.id.esc_key_ib:
                break;

            case R.id.enter_key_ib:
                break;
        }
    }
}
