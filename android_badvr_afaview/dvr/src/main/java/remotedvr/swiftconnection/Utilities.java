package remotedvr.swiftconnection;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.TypedValue;

import java.io.UnsupportedEncodingException;

import static android.content.Context.MODE_PRIVATE;

public class Utilities {
    public static void saveBooleanForIfOnPlayMode(Context context, boolean isOnPlayMode)
    {
        SharedPreferences pref = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE);
        String key = "BooleanForIfOnPlayMode";
        pref.edit().putBoolean(key, isOnPlayMode).apply();
    }

    public static boolean getBooleanForIfOnPlayMode(Context context)
    {
        String key = "BooleanForIfOnPlayMode";
        boolean result = context.getSharedPreferences(context.getPackageName(), MODE_PRIVATE).getBoolean(key, false);
        return result;
    }

    public static String stringConvertToBase64(String string) {
        try {
            return Utilities.dataConvertToBase64(string.getBytes("UTF-8"));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String dataConvertToBase64(byte[] data) {
        String base64 = Base64.encodeToString(data, Base64.DEFAULT);
        return base64;
    }

    public static String base64ConvertToString(String base64) {
        try {
            byte[] stringInByteArray = Base64.decode(base64, Base64.DEFAULT);
            return new String(stringInByteArray, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static float getValueOfDip(Context context, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }
}
