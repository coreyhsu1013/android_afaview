package com.icatchinc.dvr.Dialogs;

import java.util.Locale;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.R;

import java.util.ArrayList;
import io.itimetraveler.widget.adapter.PickerAdapter;
import io.itimetraveler.widget.model.StringItemView;
import io.itimetraveler.widget.picker.PicketOptions;
import io.itimetraveler.widget.picker.WheelPicker;
import remotedvr.swiftconnection.dvr.DVRApplication;

public class ChosenOptionTwoDialog extends BaseDialog {
    private String TAG = ChosenOptionTwoDialog.class.getName();

    public enum ChosenType {
        ChannelSound,
        Forward,
        Rewind,
        All
    }

    private int mSelectedRow = 0;
    private ChosenType mChosenType;
    private ArrayList<String> mChosenData;

    TextView title_tv;
    WheelPicker wheel_picker;
    TextView close_tv;

    public ChosenOptionTwoDialog(@NonNull FragmentActivity context, int layoutId, ChosenType chosenType) {
        super(context, layoutId);
        this.mChosenType = chosenType;
        this.mSelectedRow = 0;
    }

    public ChosenOptionTwoDialog(@NonNull FragmentActivity context, int layoutId, ArrayList<String> chosenData) {
        super(context, layoutId);
        this.mChosenData = chosenData;
    }

    @Override
    protected void onCreateForDialog(Bundle savedInstanceState) {
        this.title_tv = this.findViewById(R.id.title_tv);
        this.close_tv = this.findViewById(R.id.close_tv);
        this.close_tv.setOnClickListener(this);

        if (this.mChosenData == null) {
            this.mChosenData = new ArrayList<>();
        }
        switch (this.mChosenType) {
            case Forward:
                this.title_tv.setText(this.mActivity.getText(R.string.Speed_In));
                this.mChosenData.add("1x");
                this.mChosenData.add("2x");
                this.mChosenData.add("4x");
                this.mChosenData.add("8x");
                this.mChosenData.add("16x");
                this.mChosenData.add("32x");
                break;
            case Rewind:
                this.title_tv.setText(this.mActivity.getText(R.string.Speed_In));
                this.mChosenData.add("1x");
                this.mChosenData.add("-2x");
                this.mChosenData.add("-4x");
                this.mChosenData.add("-8x");
                this.mChosenData.add("-16x");
                this.mChosenData.add("-32x");
                break;
            case All:
                this.title_tv.setText(this.mActivity.getText(R.string.Speed_In));
                this.mChosenData.add("-32x");
                this.mChosenData.add("-16x");
                this.mChosenData.add("-8x");
                this.mChosenData.add("-4x");
                this.mChosenData.add("-2x");
                this.mChosenData.add("1x");
                this.mChosenData.add("2x");
                this.mChosenData.add("4x");
                this.mChosenData.add("8x");
                this.mChosenData.add("16x");
                this.mChosenData.add("32x");
                break;
            case ChannelSound:
                this.title_tv.setText(this.mActivity.getText(R.string.ID_TITLE_AUDIO_IN));
                DVRApplication app = (DVRApplication) this.mActivity.getApplication();
                if (app.getPeer() != null && app.m_bConnected) {
//                    this.mChosenData.add(this.mActivity.getString(R.string.ID_OPTION_AUDIO_IN_MUTE));
                    for (int i = 0; i < app.getPeer().getChannels().length ; i++) {
                        this.mChosenData.add(String.format(Locale.US, "CH%02d", i + 1));
                    }
                    this.mChosenData.add(this.mActivity.getString(R.string.ID_OPTION_AUDIO_IN_AUTO));
                }
                break;
        }

        this.wheel_picker = this.findViewById(R.id.wheel_picker);
        this.wheel_picker.setOptions(new PicketOptions.Builder()
                .backgroundColor(this.mActivity.getColor(R.color.colorPrimary1))
                .build());

        PickerAdapter adapter = new PickerAdapter() {
            @Override
            public int numberOfComponentsInWheelPicker(WheelPicker wheelPicker) {
                return 1;
            }

            @Override
            public int numberOfRowsInComponent(int component) {
                return mChosenData.size();
            }

            @Override
            public View onCreateView(ViewGroup parent, int row, int component) {
                // 某行某列显示的View，String 数据可使用默认 StringItemView 类
                String str = "";
                switch (component) {
                    case 0:
                        str = mChosenData.get(row);
                        break;
                }
                return new StringItemView(String.valueOf(str)).onCreateView(parent);
            }

            @Override
            public void onBindView(ViewGroup parent, View convertView, int row, int component) {
                // 回收的View，仅需根据某行某列刷新数据。String 数据可使用默认 StringItemView 类
                String str = "";
                switch (component) {
                    case 0:
                        str = mChosenData.get(row);
                        break;
                }
                new StringItemView(String.valueOf(str)).onBindView(parent, convertView, row);
            }
        };
        this.wheel_picker.setAdapter(adapter);
        this.wheel_picker.setOnItemSelectedListener(new WheelPicker.OnItemSelectedListener() {
            @Override
            public void onItemSelected(WheelPicker parentView, int[] position) {
                mSelectedRow = position[0];
            }
        });
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClickForDialog(View view) {
        switch (view.getId()) {
            case R.id.close_tv:
                if (this.mSelectedRow >= 0) {
                    switch (this.mChosenType) {
                        case ChannelSound:
                            if (this.mActivity instanceof MainActivity) {
                                boolean isMuteOn = false;
                                boolean isAutoSoundOn = false;
                                if (this.mSelectedRow == this.mChosenData.size() - 1) {
                                    isAutoSoundOn = true;
                                }

                                ((MainActivity) this.mActivity).setChannelSound(this.mSelectedRow, isMuteOn, isAutoSoundOn);

//                                Message msg = Message.obtain();
//                                msg.what = Event.AUDIO_PLAY;
//                                msg.arg1 = 0;
//                                DVRApplication app = (DVRApplication) this.mActivity.getApplication();
//                                app.getEvent().sendMessage(msg);
                            }
                            break;
                        case Forward: {
                            double value;
                            switch (this.mSelectedRow) {
                                case 0:
                                    value = 1;
                                    break;
                                case 1:
                                    value = 2;
                                    break;
                                case 2:
                                    value = 4;
                                    break;
                                case 3:
                                    value = 8;
                                    break;
                                case 4:
                                    value = 16;
                                    break;
                                case 5:
                                    value = 32;
                                    break;
                                default:
                                    return;
                            }

                            //((MainActivity) this.mActivity).set_pause(value);
                            ((MainActivity) this.mActivity).setSpeed(value);
                            //((MainActivity) this.mActivity).set_play(value);
                            break;
                        }
                        case Rewind: {
                            double value;
                            switch (this.mSelectedRow) {
                                case 0:
                                    value = 1;
                                    break;
                                case 1:
                                    value = -2;
                                    break;
                                case 2:
                                    value = -4;
                                    break;
                                case 3:
                                    value = -8;
                                    break;
                                case 4:
                                    value = -16;
                                    break;
                                case 5:
                                    value = -32;
                                    break;
                                default:
                                    return;
                            }
                            //((MainActivity) this.mActivity).set_pause(value);
                            ((MainActivity) this.mActivity).setSpeed(value);
                            //((MainActivity) this.mActivity).set_play(value);
                            break;
                        }
                        case All: {
                            double value;
                            switch (this.mSelectedRow) {
                                case 0:
                                    value = -32;
                                    break;
                                case 1:
                                    value = -16;
                                    break;
                                case 2:
                                    value = -8;
                                    break;
                                case 3:
                                    value = -4;
                                    break;
                                case 4:
                                    value = -2;
                                    break;
                                case 5:
                                    value = 1;
                                    break;
                                case 6:
                                    value = 2;
                                    break;
                                case 7:
                                    value = 4;
                                    break;
                                case 8:
                                    value = 8;
                                    break;
                                case 9:
                                    value = 16;
                                    break;
                                case 10:
                                    value = 32;
                                    break;
                                default:
                                    return;
                            }
                            //((MainActivity) this.mActivity).set_pause(value);
                            ((MainActivity) this.mActivity).setSpeed(value);
                            //((MainActivity) this.mActivity).set_play(value);
                            break;
                        }
                    }
                }

                this.dismiss();
                break;
        }
    }

    @Override
    public void showForDialog() {

    }
}
