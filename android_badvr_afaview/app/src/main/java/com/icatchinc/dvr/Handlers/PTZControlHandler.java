package com.icatchinc.dvr.Handlers;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Message;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bigkoo.pickerview.builder.OptionsPickerBuilder;
import com.bigkoo.pickerview.listener.OnOptionsSelectChangeListener;
import com.bigkoo.pickerview.listener.OnOptionsSelectListener;
import com.bigkoo.pickerview.view.OptionsPickerView;
import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.Dialogs.PromptDialog;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Utilities;

import java.util.ArrayList;

import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.dvr.DVRApplication;

public class PTZControlHandler extends BaseHandler implements View.OnClickListener, View.OnTouchListener, PromptDialog.PromptDialogInterface {
    protected static final String TAG = "PTZControlHandler";
    private float _xDelta;
    private float mWidthOfIndicator;

    OptionsPickerView pvOptionsForPTZ = null;
    private ArrayList<String> options1Items = new ArrayList<>();
    private ArrayList<ArrayList<String>> options2Items = new ArrayList<>();
    private ArrayList<ArrayList<ArrayList<String>>> options3Items = new ArrayList<>();
    private boolean isGoingToFlag;

    public View view_ptz;
    public ImageButton ptz_prompt_ib;
    public LinearLayout decrease_zoom_ll;
    public LinearLayout control_zoom_ll;
    public RelativeLayout increase_zoom_rl;
    public LinearLayout decrease_focus_ll;
    public LinearLayout control_focus_ll;
    public RelativeLayout increase_focus_rl;
    public LinearLayout decrease_aperture_ll;
    public LinearLayout control_aperture_ll;
    public RelativeLayout increase_aperture_rl;
    public RelativeLayout setting_preset_rl;
    public TextView current_preset_tv;
    public RelativeLayout going_preset_rl;
    public LinearLayout return_ll;
    public View total_control_line;

    public PTZControlHandler(MainActivity mActivity) {
        this.mActivity = mActivity;
        this.view_ptz = this.mActivity.findViewById(R.id.view_ptz);
        this.mRootView = this.view_ptz;
        this.ptz_prompt_ib = this.mActivity.findViewById(R.id.ptz_prompt_ib);
        this.ptz_prompt_ib.setOnClickListener(this);
        this.decrease_zoom_ll = this.mActivity.findViewById(R.id.decrease_zoom_ll);
        this.decrease_zoom_ll.setOnTouchListener(this);
        this.control_zoom_ll = this.mActivity.findViewById(R.id.control_zoom_ll);
        this.control_zoom_ll.setOnTouchListener(this);
        this.increase_zoom_rl = this.mActivity.findViewById(R.id.increase_zoom_rl);
        this.increase_zoom_rl.setOnTouchListener(this);
        this.decrease_focus_ll = this.mActivity.findViewById(R.id.decrease_focus_ll);
        this.decrease_focus_ll.setOnTouchListener(this);
        this.control_focus_ll = this.mActivity.findViewById(R.id.control_focus_ll);
        this.control_focus_ll.setOnTouchListener(this);
        this.increase_focus_rl = this.mActivity.findViewById(R.id.increase_focus_rl);
        this.increase_focus_rl.setOnTouchListener(this);
        this.decrease_aperture_ll = this.mActivity.findViewById(R.id.decrease_aperture_ll);
        this.decrease_aperture_ll.setOnTouchListener(this);
        this.control_aperture_ll = this.mActivity.findViewById(R.id.control_aperture_ll);
        this.control_aperture_ll.setOnTouchListener(this);
        this.increase_aperture_rl = this.mActivity.findViewById(R.id.increase_aperture_rl);
        this.increase_aperture_rl.setOnTouchListener(this);
        this.setting_preset_rl = this.mActivity.findViewById(R.id.setting_preset_rl);
        this.setting_preset_rl.setOnClickListener(this);
        this.current_preset_tv = this.mActivity.findViewById(R.id.current_preset_tv);
        this.going_preset_rl = this.mActivity.findViewById(R.id.going_preset_rl);
        this.going_preset_rl.setOnClickListener(this);
        this.return_ll = this.mActivity.findViewById(R.id.return_ll);
        this.return_ll.setOnClickListener(this);
        this.total_control_line = this.mActivity.findViewById(R.id.total_control_line);

        this.mWidthOfIndicator = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 23, this.mActivity.getResources().getDisplayMetrics());
    }

    public void preparePickerViewForPTZ(int availablePresetLength) {
        this.options1Items.clear();
        this.options2Items.clear();
        this.options3Items.clear();

        if (availablePresetLength <= 0) {
            this.pvOptionsForPTZ = null;
            return;
        }

        for (int i = 0; i < availablePresetLength % 1000; i+=100) {
            ArrayList<String> item2Data = new ArrayList<>();
            ArrayList<ArrayList<String>> item3Data = new ArrayList<>();
            if (i < Math.max(0, availablePresetLength % 1000 - 100)) {
                for (int a = 0; a < 10; a++) {
                    ArrayList<String> items = new ArrayList<>();
                    for (int b = 0; b < 10; b++) {
                        items.add(String.valueOf(b));
                    }
                    item2Data.add(String.valueOf(item2Data.size()));
                    item3Data.add(items);
                }
            }
            //最後一次百位數迴圈
            else {
                int rangeOfTenDigits = availablePresetLength % 100 != 0 ? availablePresetLength % 100 : 100;
                for (int c = 0; c < rangeOfTenDigits; c+=10) {
                    ArrayList<String> items = new ArrayList<>();
                    if (c < Math.max(0, rangeOfTenDigits - 10)) {
                        for (int b = 0; b < 10; b++) {
                            items.add(String.valueOf(b));
                        }
                        item3Data.add(items);
                    }
                    //最後一次十位數迴圈
                    else {
                        int rangeOfOneDigits = availablePresetLength % 10 != 0 ? availablePresetLength % 10 : 10;
                        for (int d = 0; d < rangeOfOneDigits; d++) {
                            items.add(String.valueOf(d));
                        }
                        item3Data.add(items);
                    }

                    item2Data.add(String.valueOf(item2Data.size()));
                }
            }

            this.options1Items.add(String.valueOf(this.options1Items.size()));
            this.options2Items.add(item2Data);
            this.options3Items.add(item3Data);
        }

        this.pvOptionsForPTZ = new OptionsPickerBuilder(this.mActivity, new OnOptionsSelectListener() {
            @Override
            public void onOptionsSelect(int options1, int options2, int options3, View v) {
                //返回的分别是三个级别的选中位置
                String numberForPreset = options1Items.get(options1)
                        + options2Items.get(options1).get(options2)
                        + options3Items.get(options1).get(options2).get(options3);
                PTZControlHandler.this.current_preset_tv.setText(numberForPreset);
                Message msg = Message.obtain();
                if (PTZControlHandler.this.isGoingToFlag) {
                    msg.what = Event.PEERPTZ_GOPRESET;
                }
                else {
                    msg.what = Event.PEERPTZ_SETPRESET;
                    Toast.makeText(PTZControlHandler.this.mActivity, PTZControlHandler.this.mActivity.getString(R.string.Set_Up_Preset), Toast.LENGTH_LONG).show();
                }

                msg.arg1 = Integer.parseInt(numberForPreset);
                DVRApplication app = (DVRApplication) PTZControlHandler.this.mActivity.getApplication();
                app.getEvent().sendMessage(msg);
            }
        })
                .setTitleText(this.mActivity.getString(R.string.ID_SELECT_RANGE))
                .setContentTextSize(20)//设置滚轮文字大小
                .setDividerColor(Color.LTGRAY)//设置分割线的颜色
                .setSelectOptions(0, 0)//默认选中项
                .setBgColor(Color.WHITE)
                .setTitleBgColor(Color.DKGRAY)
                .setTitleColor(Color.WHITE)
                .setCancelColor(this.mActivity.getResources().getColor(R.color.colorPrimary4, null))
                .setSubmitColor(this.mActivity.getResources().getColor(R.color.colorPrimary4, null))
                .setTextColorCenter(this.mActivity.getResources().getColor(R.color.colorPrimary1, null))
                .isRestoreItem(false)//切换时是否还原，设置默认选中第一项。
                .setOutSideColor(this.mActivity.getResources().getColor(R.color.colorPrimary1, null)) //设置外部遮罩颜色
                .setLabels("", "", "")
                .setOptionsSelectChangeListener(new OnOptionsSelectChangeListener() {
                    @Override
                    public void onOptionsSelectChanged(int options1, int options2, int options3) {
                        String str = "options1: " + options1 + "\noptions2: " + options2 + "\noptions3: " + options3;
//                        Toast.makeText(MainActivity.this, str, Toast.LENGTH_SHORT).show();
                    }
                })
                .setSubmitText(this.mActivity.getString(R.string.MSG_YES))
                .build();
        this.pvOptionsForPTZ.setPicker(this.options1Items, this.options2Items, this.options3Items);//二级选择器
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        DVRApplication app = (DVRApplication) this.mActivity.getApplication();

        switch (view.getId()) {
            case R.id.ptz_prompt_ib:
                PromptDialog ptzPromptDialog = new PromptDialog(PTZControlHandler.this.mActivity, R.layout.dialog_prompt, "ptzPromptDialog", null, PTZControlHandler.this.mActivity.getString(R.string.PTZ_Prompt), null, null, true, null);

                View.OnClickListener notShowPrompt = new View.OnClickListener() {
                    @Override
                    @android.annotation.SuppressLint("NonConstantResourceId")
                    public void onClick(View view) {
                        if (!Utilities.getShowingPTZPrompt(PTZControlHandler.this.mActivity)) {
                            Utilities.setShowingPTZPrompt(PTZControlHandler.this.mActivity, true);
                            ptzPromptDialog.check_iv.setImageDrawable(PTZControlHandler.this.mActivity.getResources().getDrawable(R.drawable.checkbox_off, null));
                        }
                        else {
                            Utilities.setShowingPTZPrompt(PTZControlHandler.this.mActivity, false);
                            ptzPromptDialog.check_iv.setImageDrawable(PTZControlHandler.this.mActivity.getResources().getDrawable(R.drawable.checkbox_on, null));
                        }
                    }};

                ptzPromptDialog.setCancelable(false);
                ptzPromptDialog.setNotShowAgainClickListener(notShowPrompt);
                ptzPromptDialog.setPromptDialogInterface(this);
                ptzPromptDialog.show();
                break;
            case R.id.setting_preset_rl:
                this.isGoingToFlag = false;
                if (this.pvOptionsForPTZ != null) {
                    this.pvOptionsForPTZ.show();
                }
                break;
            case R.id.going_preset_rl:
                this.isGoingToFlag = true;
                if (this.pvOptionsForPTZ != null) {
                    this.pvOptionsForPTZ.show();
                }
                break;
            case R.id.return_ll:
                this.mActivity.setBottomType(MainActivity.BottomType.BottomType_Live);

                Message msg = Message.obtain();
                msg.what = Event.PEERPTZ_RELEASE;
                app.getEvent().sendMessage(msg);
                break;
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public boolean onTouch(View view, MotionEvent motionEvent) {
        Message msg = null;
        boolean isControlView = true;
        switch (view.getId()) {
            case R.id.decrease_zoom_ll:
                msg = Message.obtain();
                msg.what = Event.PEERPTZ_ZOOMOUT;
                isControlView = false;
                break;
            case R.id.increase_zoom_rl:
                msg = Message.obtain();
                msg.what = Event.PEERPTZ_ZOOMIN;
                isControlView = false;
                break;
            case R.id.decrease_focus_ll:
                msg = Message.obtain();
                msg.what = Event.PEERPTZ_FOCUSOUT;
                isControlView = false;
                break;
            case R.id.increase_focus_rl:
                msg = Message.obtain();
                msg.what = Event.PEERPTZ_FOCUSIN;
                isControlView = false;
                break;
            case R.id.decrease_aperture_ll:
                msg = Message.obtain();
                msg.what = Event.PEERPTZ_IRISCLOSE;
                isControlView = false;
                break;
            case R.id.increase_aperture_rl:
                msg = Message.obtain();
                msg.what = Event.PEERPTZ_IRISOPEN;
                isControlView = false;
                break;
        }

        switch (motionEvent.getAction()) {
            case MotionEvent.ACTION_DOWN: {
                if (msg != null) {
                    DVRApplication app = (DVRApplication) this.mActivity.getApplication();
                    app.getEvent().sendMessage(msg);
                    return true;
                }
            }
            case MotionEvent.ACTION_UP: {
                if (msg != null) {
                    msg.what = Event.PEERPTZ_STOP;
                    DVRApplication app = (DVRApplication) this.mActivity.getApplication();
                    app.getEvent().sendMessage(msg);
                    return false;
                }
            }
        }

        if (!isControlView)
        {
            return false;
        }

        final float X = motionEvent.getRawX();

        switch (motionEvent.getAction()) {
            case MotionEvent.ACTION_DOWN: {
                if (this.mActivity.isNeedToFilterClicking) {
                    return true;
                }
                this.mActivity.isDraging = true;

                _xDelta = motionEvent.getRawX();
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (this.mActivity.isNeedToFilterClicking) {
                    return true;
                }

                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) view.getLayoutParams();

                int diffX = (int) (X - _xDelta + (this.total_control_line.getWidth() / 2.0) - (this.mWidthOfIndicator / 2.0));
                double maxX = this.total_control_line.getWidth();
                double minX = -(this.mWidthOfIndicator / 2.0);
                if (diffX > maxX) {
                    diffX = (int) maxX;
                }
                else if (diffX < minX) {
                    diffX = (int) minX;
                }

                layoutParams.leftMargin = diffX;
                layoutParams.removeRule(RelativeLayout.CENTER_IN_PARENT);
                view.setLayoutParams(layoutParams);

                Message msg2 = null;
                switch (view.getId()) {
                    case R.id.control_zoom_ll: {
                        if (X - _xDelta > 0) {
                            msg2 = Message.obtain();
                            msg2.what = Event.PEERPTZ_ZOOMIN;
                        }
                        else if (X - _xDelta < 0) {
                            msg2 = Message.obtain();
                            msg2.what = Event.PEERPTZ_ZOOMOUT;
                        }
                        break;
                    }
                    case R.id.control_focus_ll: {
                        if (X - _xDelta > 0) {
                            msg2 = Message.obtain();
                            msg2.what = Event.PEERPTZ_FOCUSIN;
                        }
                        else if (X - _xDelta < 0) {
                            msg2 = Message.obtain();
                            msg2.what = Event.PEERPTZ_FOCUSOUT;
                        }
                        break;
                    }
                    case R.id.control_aperture_ll: {
                        if (X - _xDelta > 0) {
                            msg2 = Message.obtain();
                            msg2.what = Event.PEERPTZ_IRISOPEN;
                        }
                        else if (X - _xDelta < 0) {
                            msg2 = Message.obtain();
                            msg2.what = Event.PEERPTZ_IRISCLOSE;
                        }
                        break;
                    }
                    default:
                        return false;
                }

                if (msg2 != null) {
                    DVRApplication app = (DVRApplication) this.mActivity.getApplication();
                    app.getEvent().sendMessage(msg2);
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) view.getLayoutParams();
                layoutParams.leftMargin = 0;
                layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT);
                view.setLayoutParams(layoutParams);

                Message msg3 = null;
                switch (view.getId()) {
                    case R.id.control_zoom_ll:
                    case R.id.control_focus_ll:
                    case R.id.control_aperture_ll:
                        msg3 = Message.obtain();
                        break;

                    default:
                        this.mActivity.isNeedToFilterClicking = false;
                        this.mActivity.isDraging = false;
                        return false;
                }

                if (msg3 != null) {
                    msg3.what = Event.PEERPTZ_STOP;
                    DVRApplication app = (DVRApplication) this.mActivity.getApplication();
                    app.getEvent().sendMessage(msg3);
                }

                this.mActivity.isNeedToFilterClicking = false;
                this.mActivity.isDraging = false;

                break;
            }
        }

        return false;
    }

    @Override
    public void onCreateForDialog(PromptDialog promptDialog, String identifier, Bundle savedInstanceState) {
        switch (identifier) {
            case "ptzPromptDialog":
                if (!Utilities.getShowingPTZPrompt(this.mActivity)) {
                    promptDialog.check_iv.setImageDrawable(this.mActivity.getResources().getDrawable(R.drawable.checkbox_on, null));
                }
                else {
                    Utilities.setShowingPTZPrompt(this.mActivity, false);
                    promptDialog.check_iv.setImageDrawable(this.mActivity.getResources().getDrawable(R.drawable.checkbox_off, null));
                }
                break;
        }
    }
}
