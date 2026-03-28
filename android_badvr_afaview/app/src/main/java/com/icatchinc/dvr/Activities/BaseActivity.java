package com.icatchinc.dvr.Activities;

import remotedvr.swiftconnection.Native.BaseNotificationActivity;

public class BaseActivity extends BaseNotificationActivity {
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
}
