package remotedvr.swiftconnection.push;

import android.content.Context;
import android.content.SharedPreferences;

import static android.content.Context.MODE_PRIVATE;

public class PushPreference {

    private final static String PUSH_PREFERENCE = "google_push";
    private final static String PUSH_REGISTER_ID = "push_r_id";

    private Context m_context;
    private SharedPreferences m_pref;


    public PushPreference(Context context) {
        m_context = context;
        m_pref = m_context.getSharedPreferences(PUSH_PREFERENCE, MODE_PRIVATE);
    }

    public void setRegisterId(String value) {
        m_pref.edit()
                .putString(PUSH_REGISTER_ID, value)
                .commit();
    }

    public String getRegisterId() {
        return m_pref.getString(PUSH_REGISTER_ID, null);
    }
}
