package com.icatchinc.dvr.Dialogs;

import java.util.Locale;

import android.content.Intent;
import android.os.Bundle;
import android.os.Message;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.MutableLiveData;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.SkuDetails;
import com.icatchinc.dvr.Activities.DvrInformationActivity;
import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.Adapters.ChosenOptionAdapter;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Utilities;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.dvr.DVRApplication;

public class ChosenOptionDialog extends BaseDialog implements CompoundButton.OnCheckedChangeListener {
    public enum ChosenType {
        Settings,
        ChannelSound
    }

    ChosenType mChosenType;
    private ArrayList<String> mChosenData = new ArrayList<>();
    //public MutableLiveData<Map<String, SkuDetails>> mSkusWithSkuDetails;
    public MutableLiveData<Map<String, ProductDetails>> mProductsWithProductDetails;
    RecyclerView setting_channel_sound_on_options_rv;
    TextView cancel_tv;
    TextView confirm_tv;

    public ChosenOptionAdapter mChosenOptionAdapter;

    public ChosenOptionDialog(@NonNull FragmentActivity context, int layoutId, ChosenType chosenType) {
        this(context, layoutId, chosenType, null);
    }

    public ChosenOptionDialog(@NonNull FragmentActivity context, int layoutId, ChosenType chosenType, MutableLiveData<Map<String, ProductDetails>> productsWithProductDetails) {
        super(context, layoutId);
        this.mChosenType = chosenType;
        //this.mSkusWithSkuDetails = skusWithSkuDetails;
        this.mProductsWithProductDetails = productsWithProductDetails;


        switch (chosenType) {
            case Settings:
                this.mChosenData.add(this.mActivity.getString(R.string.ID_TITLE_CONNECTION_INFO));

                if (this.mActivity.getResources().getBoolean(R.bool.showPromptText)) {
                    this.mChosenData.add(this.mActivity.getString(R.string.ID_TITLE_SETTING_PROMPT));
                }
                break;
            case ChannelSound:
                DVRApplication app = (DVRApplication) this.mActivity.getApplication();
                if (app.getPeer() != null && app.m_bConnected) {
                    for (int i = 0; i < app.getPeer().getChannels().length + 1; i++) {
                        switch (i) {
                            case 0:
                                this.mChosenData.add(this.mActivity.getString(R.string.ID_OPTION_AUDIO_IN_AUTO));
                                break;
                            default:
                                this.mChosenData.add(String.format(Locale.US, "Channel %d", i));
                                break;
                        }
                    }
                }
                break;
        }
    }

    @Override
    protected void onCreateForDialog(Bundle savedInstanceState) {
        this.setting_channel_sound_on_options_rv = this.findViewById(R.id.setting_channel_sound_on_options_rv);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this.mActivity);
        this.setting_channel_sound_on_options_rv.setLayoutManager(layoutManager);
        if (this.mChosenType == ChosenOptionDialog.ChosenType.Settings
                && this.mActivity.getResources().getBoolean(R.bool.showPromptText)) {
            this.mChosenOptionAdapter = new ChosenOptionAdapter(this.mActivity, this, this, this.mChosenData, this.mChosenType, this.mProductsWithProductDetails);
        }
        else {
            this.mChosenOptionAdapter = new ChosenOptionAdapter(this.mActivity, this, null, this.mChosenData, this.mChosenType, this.mProductsWithProductDetails);
        }
        this.setting_channel_sound_on_options_rv.setAdapter(this.mChosenOptionAdapter);
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(this.mActivity, DividerItemDecoration.VERTICAL);
        dividerItemDecoration.setDrawable(Objects.requireNonNull(this.mActivity.getDrawable(R.drawable.drawable_dvr_divider_item_decoration)));
        this.setting_channel_sound_on_options_rv.addItemDecoration(dividerItemDecoration);

        this.cancel_tv = this.findViewById(R.id.cancel_tv);
        this.cancel_tv.setOnClickListener(this);
        this.confirm_tv = this.findViewById(R.id.confirm_tv);
        this.confirm_tv.setOnClickListener(this);
    }

    @Override
    public void showForDialog() {

    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClickForDialog(View view) {
        switch (view.getId()) {
            case R.id.purchase_rl:
            case R.id.channel_option_rl:
                if (this.setting_channel_sound_on_options_rv != null
                        && this.mChosenOptionAdapter != null) {
                    int row = (int) view.getTag(R.id.item_position_key);

                    if (this.mChosenType == ChosenOptionDialog.ChosenType.Settings
                            && row == 2 && this.mActivity.getResources().getBoolean(R.bool.showPromptText)) {
                        return;
                    }
                    else {
                        this.mChosenOptionAdapter.setSelectedRow(row);
                    }
                }
                break;

            case R.id.cancel_tv: {
                DVRApplication app = (DVRApplication) this.mActivity.getApplication();
                Message msg = Message.obtain();
                msg.what = Event.PEERSTREAM_PLAY;
                app.getEvent().sendMessage(msg);
                this.dismiss();
                break;
            }

            case R.id.confirm_tv:
                if (this.mChosenOptionAdapter != null) {
                    switch (this.mChosenType) {
                        case ChannelSound:
                            if (this.mActivity instanceof MainActivity) {
                                boolean isMuteOn = false;
                                boolean isAutoSoundOn = false;
                                if (this.mChosenOptionAdapter.getSelectedRow() == 0) {
                                    isMuteOn = true;
                                }
                                else if (this.mChosenOptionAdapter.getSelectedRow() == this.mChosenData.size() - 1) {
                                    isAutoSoundOn = true;
                                }

                                ((MainActivity) this.mActivity).setChannelSound(this.mChosenOptionAdapter.getSelectedRow() - 1, isMuteOn, isAutoSoundOn);

//                                Message msg = Message.obtain();
//                                msg.what = Event.AUDIO_PLAY;
//                                msg.arg1 = 0;
//                                DVRApplication app = (DVRApplication) this.mActivity.getApplication();
//                                app.getEvent().sendMessage(msg);
                            }
                            break;
                        case Settings:
                            if (this.mChosenOptionAdapter.getSelectedRow() < 0) {
                                return;
                            }
                            DVRApplication app = (DVRApplication) this.mActivity.getApplication();

                            switch (this.mChosenOptionAdapter.getSelectedRow()) {
                                case 0:
                                    if (app.m_bConnected) {
                                        Intent intent = new Intent(this.mActivity, DvrInformationActivity.class);
                                        this.mActivity.startActivity(intent);
                                    }
                                    return;
                                default:
                                    if (this.mActivity instanceof MainActivity) {
                                        int skusWithSkuDetailsSize = this.mProductsWithProductDetails.getValue().size();
                                        SkuDetails skuDetails = this.mProductsWithProductDetails.getValue().values().toArray(new SkuDetails[skusWithSkuDetailsSize])[this.mChosenOptionAdapter.getSelectedRow() - 1];
                                        ((MainActivity) this.mActivity).billingViewModel.buy(skuDetails.getSku());
                                    }
                                    Message msg = Message.obtain();
                                    msg.what = Event.PEERSTREAM_PLAY;
                                    app.getEvent().sendMessage(msg);
//                                    Intent intent = new Intent(this.mActivity, SettingsActivity.class);
//                                    this.mActivity.startActivity(intent);
                                    return;
                            }
                    }
                }
                this.dismiss();
                break;
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
        switch (compoundButton.getId()) {
            case R.id.option_switch:
                Utilities.setPromptTextSwitch(this.mActivity, b);
                break;
        }
    }

    public void updateAdapterData() {
        if (this.mChosenOptionAdapter != null) {
            this.mChosenOptionAdapter.notifyDataSetChanged();
        }
    }
}
