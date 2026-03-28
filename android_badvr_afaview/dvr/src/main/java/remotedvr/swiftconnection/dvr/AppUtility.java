package remotedvr.swiftconnection.dvr;

import android.app.ActivityManager.RunningAppProcessInfo;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.annotation.RequiresApi;

import com.icatchinc.dvr.library.BuildConfig;
import com.icatchinc.dvr.library.R;

import java.util.TimeZone;

import static android.content.Context.MODE_PRIVATE;


public class AppUtility {

public static ComponentName getApplicationStatus(Context context, boolean[] isForeground, int[] flag) {
        
        ActivityUtil util = new ActivityUtil(context);
        ComponentName component = null;
  
        RunningAppProcessInfo app = util.isForegroundApp();

        if (app != null) {
            // the program comes into foreground
            
            component = util.getTopActivityForApp(app);
            isForeground[0] = true;
        }
        else {

            app = util.isBackgroundApp();
            if (app != null) {  
                // the program comes into background

                component = util.getTopActivityForApp(app);
                flag[0] |= Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT;
            }
        }
        
        if (component == null) {
            // the program is finished, re-launch main activity
            
            component = new ComponentName(context.getPackageName(), 
                    context.getString(R.string.rootPackName) + ".RemoteDVRActivity");
        }

        return component;
    }


    public static boolean getTopActivity(Context context, ComponentName[] topActivity) {
        
        ActivityUtil util = new ActivityUtil(context);
        RunningAppProcessInfo app = util.isForegroundApp();
        if (app == null)
            return false;
        
        topActivity[0] = util.getTopActivityForApp(app);
        return true;
    }

    public static void saveBooleanForNeedingFilterHardwareDecoding(Context context, boolean isNeedingFilterHardwareDecoding)
    {
        SharedPreferences pref = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String key = "NeedingFilterHardwareDecoding";
        pref.edit().putBoolean(key, isNeedingFilterHardwareDecoding).apply();
    }

    public static boolean getBooleanForNeedingFilterHardwareDecoding(Context context)
    {
        String key = "NeedingFilterHardwareDecoding";
        boolean result = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE).getBoolean(key, false);
        return result;
    }

    public static void saveBooleanForTryOpenHWdecoder(Context context, boolean isTryOpenHWdecoder)
    {
        SharedPreferences pref = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String key = "TryOpenHWdecoder";
        pref.edit().putBoolean(key, isTryOpenHWdecoder).apply();
    }

    public static boolean getBooleanForTryOpenHWdecoder(Context context)
    {
        String key = "TryOpenHWdecoder";
        boolean result = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE).getBoolean(key, false);
        return result;
    }

    public static void saveBooleanForOpenHWdecoderFailed(Context context, boolean isOpenHWdecoderFailed)
    {
        SharedPreferences pref = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String key = "OpenHWdecoderFailed";
        pref.edit().putBoolean(key, isOpenHWdecoderFailed).apply();
    }

    public static boolean getBooleanForOpenHWdecoderFailed(Context context)
    {
        String key = "OpenHWdecoderFailed";
        boolean result = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE).getBoolean(key, false);
        return result;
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

    public static int getDefaultOffsetInSecond()
    {
        TimeZone timeZone = TimeZone.getDefault();
        int DSTSavings = timeZone.getDSTSavings() == 0 ? 0 : timeZone.getDSTSavings() / 1000;
        int defaultOffset = timeZone.getRawOffset() == 0 ? 0 : timeZone.getRawOffset() / 1000;
        return defaultOffset + DSTSavings;
    }
}
