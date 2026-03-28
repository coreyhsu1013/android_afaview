package com.icatchinc.dvr.Receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.Utilities;

public class GlobalReceiver extends BroadcastReceiver {
    private static final String TAG = GlobalReceiver.class.getSimpleName();

    public enum CommandForOtherApp {
        SwitchExecutingMode("SwitchExecutingMode");

        public String name;

        CommandForOtherApp(String name) {
            this.name = name;
        }

//        public CommandForOtherApp getCommandByName(String name) {
//            CommandForOtherApp.valueOf(name);
//            switch (name) {
//                case "SwitchAllSchedules":
//                    return CommandForOtherApp.SwitchAllSchedules;
//                case "HandleHoneygain":
//                    return CommandForOtherApp.HandleHoneygain;
//            }
//
//            return null;
//        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null) {
            if (intent.getAction() != null) {
                switch (intent.getAction()) {
                    case Intent.ACTION_BOOT_COMPLETED:
                    case "android.intent.action.QUICKBOOT_POWERON":
                    case "com.htc.intent.action.QUICKBOOT_POWERON":
                    case Intent.ACTION_EXTERNAL_APPLICATIONS_AVAILABLE: {
//                        if (RunTimeService.getInstance() == null) {
//                            context.startService(new Intent(context, RunTimeService.class));
//                        }
                        break;
                    }

                    case Meta.COMMANDS_IN_OTHER_APPS_WORKING_ACTION:
                        if (intent.getStringExtra(Meta.COMMAND_FOR_OTHER_APP_KEY) != null) {
                            CommandForOtherApp commandForOtherApp;
                            try {
                                commandForOtherApp = CommandForOtherApp.valueOf(intent.getStringExtra(Meta.COMMAND_FOR_OTHER_APP_KEY));
                                switch (commandForOtherApp) {
                                    case SwitchExecutingMode:
                                        int executingMode = intent.getIntExtra(Meta.EXECUTING_MODE_KEY, 0);
                                        Utilities.updateExecutingMode(context, executingMode);
                                        Intent intent1 = new Intent(Meta.UPDATE_AD_EXECUTING_MODE);
                                        intent1.putExtra(Meta.EXECUTING_MODE_KEY, executingMode);
                                        context.sendBroadcast(intent1);

                                        String mode = "使用者模式";
                                        if (executingMode == 1) {
                                            mode = "機器模式";

//                                            Process suProcess;
//                                            DataOutputStream os = null;
//                                            try {
//                                                suProcess = Runtime.getRuntime().exec("su");
//                                                os = new DataOutputStream(suProcess.getOutputStream());
//                                                os.writeBytes("adb shell\n");
//                                                os.flush();
//                                                os.writeBytes("settings put secure enabled_accessibility_services remote.iWatchDVR.Badvr/com.icatchinc.dvr.Services.MyAccessibilityService; settings put secure accessibility_enabled 1" + "\n");
//                                                os.flush();
//                                            } catch (IOException e) {
//                                                Log.e(TAG, String.format("IOException = %s, ", e.toString()));
//                                                e.printStackTrace();
//                                            } finally {
//                                                if (os != null) {
//                                                    try {
//                                                        os.close();
//                                                    } catch (IOException e) {
//                                                        e.printStackTrace();
//                                                    }
//                                                }
//                                            }
//
//                                            new Handler().postDelayed(new Runnable() {
//                                                @Override
//                                                public void run() {
//                                                    Intent launchIntent = Utilities.getLaunchIntent(context, Meta.BADVR_PACKAGE_NAME);
//                                                    context.startActivity(launchIntent);
//                                                }
//                                            }, 2 * 1000);
                                        }
                                        Toast.makeText(context, String.format("目前模式為：%s", mode), Toast.LENGTH_LONG).show();
                                        break;
                                }
                            }
                            catch (IllegalArgumentException e) {

                            }
                        }
                        break;

                    default:
//                        Intent intent = new Intent();
//                        intent.setClassName("remote.iWatchDVR.Badvr", "com.icatchinc.dvr.Receivers.GlobalReceiver");
//                        intent.setAction("COMMANDS_IN_OTHER_APPS_WORKING_ACTION");
//                        intent.putExtra("COMMAND_FOR_OTHER_APP_KEY", "SwitchExecutingMode");
//                        intent.putExtra("EXECUTING_MODE_KEY", 1);
//                        sendBroadcast(intent);

                        break;
                }
            }
        }
    }
}
