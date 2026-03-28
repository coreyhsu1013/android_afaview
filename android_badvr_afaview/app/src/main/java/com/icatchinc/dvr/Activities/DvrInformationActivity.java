package com.icatchinc.dvr.Activities;

import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Adapters.DvrInformationAdapter;
import com.icatchinc.dvr.R;

import java.util.ArrayList;

import remotedvr.swiftconnection.dvr.DVRApplication;

public class DvrInformationActivity extends BaseActivity implements View.OnClickListener {
    private ArrayList<String> mDvrInformationTitles = new ArrayList<>();
    private ArrayList<String> mDvrInformationData = new ArrayList<>();

    RecyclerView dvr_information_rv;
    DvrInformationAdapter mDvrInformationAdapter;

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
    }

    private void initUI() {
        this.dvr_information_rv = this.findViewById(R.id.dvr_information_rv);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        this.dvr_information_rv.setLayoutManager(layoutManager);
        this.mDvrInformationAdapter = new DvrInformationAdapter(this, this.mDvrInformationTitles, this.mDvrInformationData);
        this.dvr_information_rv.setAdapter(this.mDvrInformationAdapter);
    }

    @Override
    public void onClick(View view) {

    }
}
