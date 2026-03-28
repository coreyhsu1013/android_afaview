package com.icatchinc.dvr.Activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.R;

public class SettingsActivity extends BaseActivity implements View.OnClickListener {
    TextView purchases_pro_version_tv;
    RecyclerView purchases_rv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        this.initUI();
    }

    private void initUI() {
        this.purchases_rv = this.findViewById(R.id.purchases_rv);
        this.purchases_pro_version_tv = this.findViewById(R.id.purchases_pro_version_tv);

        if (!getResources().getBoolean(R.bool.showInAppBilling)) {
            this.purchases_rv.setVisibility(View.GONE);
            this.purchases_pro_version_tv.setVisibility(View.VISIBLE);
        }
        else {
            this.purchases_rv.setVisibility(View.VISIBLE);
            this.purchases_pro_version_tv.setVisibility(View.GONE);
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
//            case R.id.purchases_pro_version_tv:
//                break;
        }
    }
}
