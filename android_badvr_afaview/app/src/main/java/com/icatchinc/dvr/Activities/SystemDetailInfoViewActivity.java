package com.icatchinc.dvr.Activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Adapters.SystemDetailInfoAdapter;
import com.icatchinc.dvr.R;

public class SystemDetailInfoViewActivity extends BaseActivity implements View.OnClickListener{

    RecyclerView system_detail_info_rv;
    TextView back_tv;

    SystemDetailInfoAdapter mSystemDetailInfoAdapter;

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
