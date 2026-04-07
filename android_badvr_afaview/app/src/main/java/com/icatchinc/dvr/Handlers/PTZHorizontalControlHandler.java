package com.icatchinc.dvr.Handlers;

import android.graphics.Color;
import android.os.Message;
import android.util.Size;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bigkoo.pickerview.builder.OptionsPickerBuilder;
import com.bigkoo.pickerview.listener.OnOptionsSelectChangeListener;
import com.bigkoo.pickerview.listener.OnOptionsSelectListener;
import com.bigkoo.pickerview.view.OptionsPickerView;
import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Utilities;

import java.util.ArrayList;

import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.dvr.DVRApplication;

public class PTZHorizontalControlHandler extends BaseHandler implements View.OnClickListener, View.OnTouchListener {
    protected static final String TAG = "PTZHorizontalControl";

    enum SelectedType {
        Zoom,
        Focus,
        Aperture,
        None
    }

    private float _xDelta;
    private float mWidthOfIndicator;
    private SelectedType mSelectedType = SelectedType.None;

    OptionsPickerView pvOptionsForPTZ = null;
    private ArrayList<String> options1Items = new ArrayList<>();
    private ArrayList<ArrayList<String>> options2Items = new ArrayList<>();
    private ArrayList<ArrayList<ArrayList<String>>> options3Items = new ArrayList<>();
    private boolean isGoingToFlag;

    public View view_ptz;
    RelativeLayout control_rl;
    LinearLayout show_preset_ll;
    LinearLayout decrease_ll;
    LinearLayout control_ll;
    RelativeLayout increase_rl;
    TextView current_preset_tv;
    LinearLayout zoom_title_ll;
    LinearLayout focus_title_ll;
    LinearLayout aperture_title_ll;
    LinearLayout setting_preset_title_ll;
    LinearLayout going_preset_title_ll;
    LinearLayout return_title_ll;
    TextView setting_preset_tv;
    View total_control_line;

    public PTZHorizontalControlHandler(MainActivity mActivity) {
        this.mActivity = mActivity;
        this.view_ptz = this.mActivity.findViewById(R.id.view_ptz);
        this.mRootView = this.view_ptz;
        this.control_rl = this.mActivity.findViewById(R.id.control_rl);
        this.show_preset_ll = this.mActivity.findViewById(R.id.show_preset_ll);
        this.decrease_ll = this.mActivity.findViewById(R.id.decrease_ll);
        this.decrease_ll.setOnTouchListener(this);
        this.control_ll = this.mActivity.findViewById(R.id.control_ll);
        this.control_ll.setOnTouchListener(this);
        this.increase_rl = this.mActivity.findViewById(R.id.increase_rl);
        this.increase_rl.setOnTouchListener(this);
        this.zoom_title_ll = this.mActivity.findViewById(R.id.zoom_title_ll);
        this.zoom_title_ll.setOnClickListener(this);
        this.focus_title_ll = this.mActivity.findViewById(R.id.focus_title_ll);
        this.focus_title_ll.setOnClickListener(this);
        this.aperture_title_ll = this.mActivity.findViewById(R.id.aperture_title_ll);
        this.aperture_title_ll.setOnClickListener(this);
        this.setting_preset_title_ll = this.mActivity.findViewById(R.id.setting_preset_title_ll);
        this.setting_preset_title_ll.setOnClickListener(this);
        this.going_preset_title_ll = this.mActivity.findViewById(R.id.going_preset_title_ll);
        this.going_preset_title_ll.setOnClickListener(this);
        this.return_title_ll = this.mActivity.findViewById(R.id.return_title_ll);
        this.return_title_ll.setOnClickListener(this);
        this.current_preset_tv = this.mActivity.findViewById(R.id.current_preset_tv);
        this.total_control_line = this.mActivity.findViewById(R.id.total_control_line);
        this.setting_preset_tv = this.mActivity.findViewById(R.id.setting_preset_tv);

        this.mWidthOfIndicator = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 23, this.mActivity.getResources().getDisplayMetrics());

        ViewTreeObserver viewTreeObserver1 = this.control_rl.getViewTreeObserver();
        if (viewTreeObserver1.isAlive()) {
            viewTreeObserver1.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    control_rl.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    Size screenSize = Utilities.getSizeOfScreen(PTZHorizontalControlHandler.this.mActivity);
                    float widthOfSix = screenSize.getWidth() / (float)6.0;
                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) control_rl.getLayoutParams();
                    layoutParams.leftMargin = (int) ((widthOfSix + widthOfSix / 2.0) - (control_rl.getWidth() / 2.0));
                    control_rl.setLayoutParams(layoutParams);
                }
            });
        }

        ViewTreeObserver viewTreeObserver2 = this.show_preset_ll.getViewTreeObserver();
        if (viewTreeObserver2.isAlive()) {
            viewTreeObserver2.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    show_preset_ll.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    Size screenSize = Utilities.getSizeOfScreen(PTZHorizontalControlHandler.this.mActivity);
                    float widthOfSix = screenSize.getWidth() / (float)6.0;
                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) show_preset_ll.getLayoutParams();
                    layoutParams.rightMargin = (int) ((widthOfSix + widthOfSix / 2.0) - (show_preset_ll.getWidth() / 2.0));
                    show_preset_ll.setLayoutParams(layoutParams);
                }
            });
        }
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
                PTZHorizontalControlHandler.this.current_preset_tv.setText(numberForPreset);
                Message msg = Message.obtain();
                if (PTZHorizontalControlHandler.this.isGoingToFlag) {
                    msg.what = Event.PEERPTZ_GOPRESET;
                    PTZHorizontalControlHandler.this.setting_preset_tv.setText(PTZHorizontalControlHandler.this.mActivity.getString(R.string.Go));
                }
                else {
                    msg.what = Event.PEERPTZ_SETPRESET;
                    PTZHorizontalControlHandler.this.setting_preset_tv.setText(PTZHorizontalControlHandler.this.mActivity.getString(R.string.Setting));
                }

                msg.arg1 = Integer.parseInt(numberForPreset);
                DVRApplication app = (DVRApplication) PTZHorizontalControlHandler.this.mActivity.getApplication();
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
            case R.id.zoom_title_ll:
                if (this.mSelectedType != SelectedType.Zoom) {
                    this.mSelectedType = SelectedType.Zoom;
                    this.zoom_title_ll.setBackgroundColor(this.mActivity.getResources().getColor(R.color.colorPrimary4, null));
                }
                else {
                    this.mSelectedType = SelectedType.None;
                    this.zoom_title_ll.setBackgroundColor(Color.parseColor("#00000000"));
                }

                this.focus_title_ll.setBackgroundColor(Color.parseColor("#00000000"));
                this.aperture_title_ll.setBackgroundColor(Color.parseColor("#00000000"));
                break;
            case R.id.focus_title_ll:
                if (this.mSelectedType != SelectedType.Focus) {
                    this.mSelectedType = SelectedType.Focus;
                    this.focus_title_ll.setBackgroundColor(this.mActivity.getResources().getColor(R.color.colorPrimary4, null));
                }
                else {
                    this.mSelectedType = SelectedType.None;
                    this.focus_title_ll.setBackgroundColor(Color.parseColor("#00000000"));
                }
                this.zoom_title_ll.setBackgroundColor(Color.parseColor("#00000000"));
                this.aperture_title_ll.setBackgroundColor(Color.parseColor("#00000000"));
                break;
            case R.id.aperture_title_ll:
                if (this.mSelectedType != SelectedType.Aperture) {
                    this.mSelectedType = SelectedType.Aperture;
                    this.aperture_title_ll.setBackgroundColor(this.mActivity.getResources().getColor(R.color.colorPrimary4, null));
                }
                else {
                    this.mSelectedType = SelectedType.None;
                    this.aperture_title_ll.setBackgroundColor(Color.parseColor("#00000000"));
                }
                this.zoom_title_ll.setBackgroundColor(Color.parseColor("#00000000"));
                this.focus_title_ll.setBackgroundColor(Color.parseColor("#00000000"));
                break;
            case R.id.setting_preset_title_ll:
                this.isGoingToFlag = false;
                if (this.pvOptionsForPTZ != null) {
                    this.pvOptionsForPTZ.show();
                }
                break;
            case R.id.going_preset_title_ll:
                this.isGoingToFlag = true;
                if (this.pvOptionsForPTZ != null) {
                    this.pvOptionsForPTZ.show();
                }
                break;
            case R.id.return_title_ll:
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
        switch (view.getId()) {
            case R.id.decrease_ll:
                switch (this.mSelectedType) {
                    case Zoom:
                        msg = Message.obtain();
                        msg.what = Event.PEERPTZ_ZOOMOUT;
                        break;
                    case Focus:
                        msg = Message.obtain();
                        msg.what = Event.PEERPTZ_FOCUSOUT;
                        break;
                    case Aperture:
                        msg = Message.obtain();
                        msg.what = Event.PEERPTZ_IRISCLOSE;
                        break;
                }
                break;
            case R.id.increase_rl:
                switch (this.mSelectedType) {
                    case Zoom:
                        msg = Message.obtain();
                        msg.what = Event.PEERPTZ_ZOOMIN;
                        break;
                    case Focus:
                        msg = Message.obtain();
                        msg.what = Event.PEERPTZ_FOCUSIN;
                        break;
                    case Aperture:
                        msg = Message.obtain();
                        msg.what = Event.PEERPTZ_IRISOPEN;
                        break;
                }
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

        final float X = motionEvent.getRawX();

        switch (view.getId()) {
            case R.id.control_ll: {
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
                        switch (this.mSelectedType) {
                            case Zoom: {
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
                            case Focus: {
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
                            case Aperture: {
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
                        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) view.getLayoutParams();;
                        layoutParams.leftMargin = 0;
                        layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT);
                        view.setLayoutParams(layoutParams);

                        if (this.mSelectedType != SelectedType.None) {
                            Message msg3 = Message.obtain();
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
        }

        return false;
    }
}
