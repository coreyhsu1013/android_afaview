package com.icatchinc.dvr;

import java.util.Locale;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Point;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Size;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;

import com.icatchinc.dvr.Services.MyAccessibilityService;

import java.util.ArrayList;
import java.util.HashMap;

import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.DVRHosts;

import static android.content.Context.MODE_PRIVATE;

public class Utilities {
    public static ArrayList<Object> getInfosWithFunction(Activity activity, int position) {
        DVRApplication app = (DVRApplication) activity.getApplication();

        ArrayList<Object> infos = new ArrayList<>();
        switch (position) {
            case 0:
                if (app.m_bConnected) {
                    infos.add(R.drawable.btn_disconnect);
                } else {
                    infos.add(R.drawable.selector_homefunction_manage_dvr);
                }
                break;
            case 1:
                infos.add(R.drawable.selector_homefunction_switch_dvr);
                break;
            case 2:
                infos.add(R.drawable.selector_homefunction_ptz);
                break;
            case 3:
                if (app.m_bConnected) {
                    if (app.getPreference().getAudioChBits() == 0) {
                        infos.add(R.drawable.selector_homefunction_voice_disabled);
                    }
                    else {
                        infos.add(R.drawable.selector_homefunction_voice_enabled);
                    }
                }
                else {
                    infos.add(R.drawable.selector_homefunction_voice_disabled);
                }
                break;
            case 4:
                switch (BuildConfig.FLAVOR) {
                    case "afa":
                        // Show different icon based on current split state
                        if (app != null && app.getPreference() != null && app.getPreference().getDivide() == 1) {
                            infos.add(R.drawable.selector_homefunction_split_screen);
                        } else {
                            infos.add(R.drawable.selector_homefunction_split_screen);
                        }
                        break;
                    default:
                        infos.add(R.drawable.selector_homefunction_split_screen);
                        break;
                }
                break;
            case 5:
                switch (BuildConfig.FLAVOR) {
                    case "afa":
                        infos.add(R.drawable.ic_voice_search);
                        break;
                    default:
                        if (app != null && app.getPreference() != null) {
                            if (app.getPreference().getStreamActive() == 1) {
                                infos.add(R.drawable.selector_homefunction_lq2hq);
                            } else {
                                infos.add(R.drawable.selector_homefunction_hq2lq);
                            }
                        }
                        break;
                }
                break;
            case 6:
                infos.add(R.drawable.selector_homefunction_playing_video);
                break;
            case 7:
                switch (BuildConfig.FLAVOR) {
                    case "badvr":
                        infos.add(R.drawable.selector_homefunction_notification);
                        break;
                    case "afa":
                        infos.add(R.drawable.selector_homefunction_voice);
                        break;
                }
                break;
            case 8:
                switch (BuildConfig.FLAVOR) {
                    case "badvr":
                        infos.add(R.drawable.selector_homefunction_voice);
                        break;
                    case "afa":
                        infos.add(R.drawable.selector_playfunction_download_start);
                        break;
                }
                break;
            case 9:
                infos.add(R.drawable.selector_homefunction_setting);
                break;
        }

        return infos;
    }

    public static String getNameWithFunction(Activity activity, int position) {
        DVRApplication app = (DVRApplication) activity.getApplication();

        switch (position) {
            case 0:
                if (app.m_bConnected) {
                    return activity.getString(R.string.disconnect_button);
                }
                else {
                    return activity.getString(R.string.connect_button);
                }
            case 1:
                return activity.getString(R.string.relay_button);
            case 2:
                return activity.getString(R.string.ptz_button);
            case 3:
                return activity.getString(R.string.sound_button);
            case 4:
                switch (BuildConfig.FLAVOR) {
                    case "afa":
                        return activity.getString(R.string.split_toggle_button);
                    default:
                        return activity.getString(R.string.multi_screen_button);
                }
            case 5:
                switch (BuildConfig.FLAVOR) {
                    case "afa":
                        return activity.getString(R.string.ai_search_button);
                    default:
                        return activity.getString(R.string.quality_button);
                }
            case 6:
                return activity.getString(R.string.playback_button);
            case 7:
                switch (BuildConfig.FLAVOR) {
                    case "badvr":
                        return activity.getString(R.string.notification_button);
                    case "afa":
                        return activity.getString(R.string.voice_button);
                }
            case 8:
                switch (BuildConfig.FLAVOR) {
                    case "afa":
                        return activity.getString(R.string.quick_download_button);
                    default:
                        return activity.getString(R.string.voice_button);
                }
            case 9:
                switch (BuildConfig.FLAVOR) {
                    case "afa":
                        return activity.getString(R.string.settings_button);
                    default:
                        return activity.getString(R.string.system_button);
                }
            default:
                return "";
        }
    }

    public static void saveDefaultConnectionInfo(Context context, Bundle defaultConnectionInfo)
    {
        SharedPreferences pref = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String id = defaultConnectionInfo.getString(DVRHosts.DVR._ID);
        String idKey = "IdForDefaultConnectionInfo";
        pref.edit().putString(idKey, id).apply();

        String name = defaultConnectionInfo.getString(DVRHosts.DVR.NAME);
        String nameKey = "NameForDefaultConnectionInfo";
        pref.edit().putString(nameKey, name).apply();

        String host = defaultConnectionInfo.getString(DVRHosts.DVR.HOST);
        String hostKey = "HostForDefaultConnectionInfo";
        pref.edit().putString(hostKey, host).apply();

        String port = defaultConnectionInfo.getString(DVRHosts.DVR.PORT);
        String portKey = "PortForDefaultConnectionInfo";
        pref.edit().putString(portKey, port).apply();

        String user = defaultConnectionInfo.getString(DVRHosts.DVR.USER);
        String userKey = "UserForDefaultConnectionInfo";
        pref.edit().putString(userKey, user).apply();

        String password = defaultConnectionInfo.getString(DVRHosts.DVR.PASSWORD);
        String passwordKey = "PasswordForDefaultConnectionInfo";
        pref.edit().putString(passwordKey, password).apply();
    }

    public static void deleteDefaultConnectionInfo(Context context)
    {
        SharedPreferences pref = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String idKey = "IdForDefaultConnectionInfo";
        pref.edit().remove(idKey).apply();

        String nameKey = "NameForDefaultConnectionInfo";
        pref.edit().remove(nameKey).apply();

        String hostKey = "HostForDefaultConnectionInfo";
        pref.edit().remove(hostKey).apply();

        String portKey = "PortForDefaultConnectionInfo";
        pref.edit().remove(portKey).apply();

        String userKey = "UserForDefaultConnectionInfo";
        pref.edit().remove(userKey).apply();

        String passwordKey = "PasswordForDefaultConnectionInfo";
        pref.edit().remove(passwordKey).apply();
    }

    public static Bundle getDefaultConnectionInfo(Context context)
    {
        Bundle bundle = new Bundle();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String idKey = "IdForDefaultConnectionInfo";
        String id = sharedPreferences.getString(idKey, "");
        bundle.putString(DVRHosts.DVR._ID, id);
        String nameKey = "NameForDefaultConnectionInfo";
        String name = sharedPreferences.getString(nameKey, "");
        bundle.putString(DVRHosts.DVR.NAME, name);
        String hostKey = "HostForDefaultConnectionInfo";
        String host = sharedPreferences.getString(hostKey, "");
        bundle.putString(DVRHosts.DVR.HOST, host);
        String portKey = "PortForDefaultConnectionInfo";
        String port = sharedPreferences.getString(portKey, "");
        bundle.putString(DVRHosts.DVR.PORT, port);
        String userKey = "UserForDefaultConnectionInfo";
        String user = sharedPreferences.getString(userKey, "");
        bundle.putString(DVRHosts.DVR.USER, user);
        String passwordKey = "PasswordForDefaultConnectionInfo";
        String password = sharedPreferences.getString(passwordKey, "");
        bundle.putString(DVRHosts.DVR.PASSWORD, password);

        if (!id.isEmpty() && !name.isEmpty()
                && !host.isEmpty() && !port.isEmpty()
                && !user.isEmpty() && !password.isEmpty()) {
            return bundle;
        }
        else {
            return null;
        }
    }

    public static void saveLastAdUpdateDate(Context context, String lastAdUpdateDate)
    {
        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String key = "LastAdUpdateDate";
        pref.edit().putString(key, lastAdUpdateDate).apply();
    }

    public static String getLastAdUpdateDate(Context context)
    {
        String key = "LastAdUpdateDate";
        String result = context.getApplicationContext().getSharedPreferences(context.getPackageName(), MODE_PRIVATE).getString(key, "");
        return result;
    }

    public static void updateExecutingMode(Context context, int executingMode)
    {
        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String key = "ExecutingMode";
        pref.edit().putInt(key, executingMode).apply();
    }

    public static int getExecutingMode(Context context)
    {
        String key = "ExecutingMode";
        int result = context.getApplicationContext().getSharedPreferences(context.getPackageName(), MODE_PRIVATE).getInt(key, 0);
        return result;
    }

    public static void setPromptTextSwitch(Context context, boolean isEnable)
    {
        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String key = "PromptTextSwitch";
        pref.edit().putBoolean(key, isEnable).apply();
    }

    public static boolean getPromptTextSwitch(Context context)
    {
        String key = "PromptTextSwitch";
        boolean result = context.getApplicationContext().getSharedPreferences(context.getPackageName(), MODE_PRIVATE).getBoolean(key, false);
        return result;
    }

    public static void setShowingPTZPrompt(Context context, boolean isEnable)
    {
        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String key = "ShowingPTZPrompt";
        pref.edit().putBoolean(key, isEnable).apply();
    }

    public static boolean getShowingPTZPrompt(Context context)
    {
        String key = "ShowingPTZPrompt";
        boolean result = context.getApplicationContext().getSharedPreferences(context.getPackageName(), MODE_PRIVATE).getBoolean(key, true);
        return result;
    }

    public static boolean isAccessibilitySettingsOn(Context mContext) {
        int accessibilityEnabled = 0;
        final String service = mContext.getPackageName() + "/" + MyAccessibilityService.class.getCanonicalName();
        try {
            accessibilityEnabled = Settings.Secure.getInt(
                    mContext.getApplicationContext().getContentResolver(),
                    android.provider.Settings.Secure.ACCESSIBILITY_ENABLED);
//            Log.e(TAG, "accessibilityEnabled = " + accessibilityEnabled);
        } catch (Settings.SettingNotFoundException e) {
//            Log.e(TAG, "Error finding setting, default accessibility to not found: "
//                    + e.getMessage());
        }
        TextUtils.SimpleStringSplitter mStringColonSplitter = new TextUtils.SimpleStringSplitter(':');

        if (accessibilityEnabled == 1) {
//            Log.e(TAG, "***ACCESSIBILITY IS ENABLED*** -----------------");
            String settingValue = Settings.Secure.getString(
                    mContext.getApplicationContext().getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (settingValue != null) {
                mStringColonSplitter.setString(settingValue);
                while (mStringColonSplitter.hasNext()) {
                    String accessibilityService = mStringColonSplitter.next();

//                    Log.e(TAG, "-------------- > accessibilityService :: " + accessibilityService + " " + service);
                    if (accessibilityService.equalsIgnoreCase(service)) {
//                        Log.v(TAG, "We've found the correct setting - accessibility is switched on!");
                        return true;
                    }
                }
            }
        }
        else {
//            Log.e(TAG, "***ACCESSIBILITY IS DISABLED***");
        }

        return false;
    }

    public static void showOpeningACCToast(Context context) {
        Toast.makeText(context, String.format(Locale.US, "請開啟 %s 無障礙設定，以致正常使用。", BuildConfig.FLAVOR.toUpperCase()), Toast.LENGTH_LONG).show();
    }

    public static Intent getLaunchIntent(Context context, String packageName) {
        return context.getPackageManager().getLaunchIntentForPackage(packageName);
    }

    public static Size getSizeOfText(Context context, String text, int textSize, int textUnit) {
        TextView textView = new TextView(context);
        textView.setText(text);
        textView.setTextSize(textUnit, textSize);
        int widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int heightMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        textView.measure(widthMeasureSpec, heightMeasureSpec);
        return new Size(textView.getMeasuredWidth(), textView.getMeasuredHeight());
    }

    public static Size getSizeOfScreen(Context context) {
        WindowManager window = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = window.getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        int deviceWidth = size.x;
        int deviceHeight = size.y;

        return new Size(deviceWidth, deviceHeight);
    }

    public static String getStringFormatStorageSize(long size) {

        float value = 1024;
        if (size < 1024)
            return Long.toString(size) + " bytes";

        if (size < value * 1024)
            return Float.toString(size / value) + " KB";

        value = value * 1024;
        if (size < value * 1024)
            return Float.toString(size / value) + " MB";

        value = value * 1024;
        if (size < value * 1024)
            return Float.toString(size / value) + " GB";

        return "--";
    }

    public static int getChannelBits(HashMap<Integer, Boolean> selectedChannels) {
        int chbits = 0;
        for (int i = 0; i < selectedChannels.size() - 1; i++) {

            if (selectedChannels.get(i + 1))
                chbits |= 1 << i;
        }

        return chbits;
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    public static Uri getMediaStoreInsertUri(String displayName, String mimeType, Context context)
    {
        Uri externalUri = MediaStore.Downloads.EXTERNAL_CONTENT_URI;

        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.Files.FileColumns.DISPLAY_NAME, displayName);
        contentValues.put(MediaStore.Files.FileColumns.MIME_TYPE, mimeType);
        contentValues.put(MediaStore.Files.FileColumns.DATE_ADDED, System.currentTimeMillis() / 1000);
        contentValues.put(MediaStore.Files.FileColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + BuildConfig.FLAVOR);
        contentValues.put(MediaStore.Files.FileColumns.DATE_TAKEN, System.currentTimeMillis());

        Uri fileUri = context.getContentResolver().insert(externalUri, contentValues);
        return fileUri;
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    public static Cursor getMediaStoreQueryCursor(Context context)
    {
        Uri externalUri = MediaStore.Downloads.EXTERNAL_CONTENT_URI;

        String[] projection = new String[] {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.MIME_TYPE,
                MediaStore.Video.Media.DATE_ADDED
        };

        String selection = MediaStore.Video.Media.MIME_TYPE +
                " = ?";

        String[] selectionArgs = new String[] {
                "video/mp4"
        };

        String sortOrder = MediaStore.Video.Media.DATE_ADDED + " ASC";

        Cursor cursor = context.getContentResolver().query(externalUri, projection, selection, selectionArgs, sortOrder);
        return cursor;
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    public static int getMediaStoreDeleteResult(Context context, Uri uri, long id)
    {
        String where = MediaStore.Video.Media._ID +
                " = ?";

        String[] selectionArgs = new String[] {
                Long.toString(id)
        };


        int result = context.getContentResolver().delete(uri, where, selectionArgs);
        return result;
    }
}
