package com.icatchinc.dvr.Activities;

import android.app.Activity;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.util.Log;
import android.widget.TextView;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

import remotedvr.swiftconnection.dvr.DVRApplication;

/**
 * Debug-only probe Activity. Sends a fixed list of XML config probes to the
 * currently connected DVR's tunnel (127.0.0.1:localPort) using the same
 * POST /dvr/cmd + Basic Auth pattern as PushControl. Logs each result and
 * writes /sdcard/Download/dvr_probe.txt.
 *
 * Usage: connect to a DVR in AFA app first, then:
 *   adb shell am start -n com.icatchinc.dvr.afa/com.icatchinc.dvr.Activities.DvrConfigProbeActivity
 *   adb logcat -s DvrConfigProbe
 */
public class DvrConfigProbeActivity extends Activity {

    private static final String TAG = "DvrConfigProbe";

    private static final String[] PROBES = {
            "<DVR><GetEmailConfig/></DVR>",
            "<DVR><GetSmtpConfig/></DVR>",
            "<DVR><GetMailConfig/></DVR>",
            "<DVR><GetNetworkConfig/></DVR>",
            "<DVR><GetRecordSchedule/></DVR>",
            "<DVR><GetMotionConfig/></DVR>",
            "<DVR><GetSystemConfig/></DVR>",
            "<DVR><GetDeviceInfo/></DVR>",
            "<DVR><GetUserConfig/></DVR>",
            "<DVR><GetAlarmConfig/></DVR>",
            "<DVR><GetConfig/></DVR>",
            "<DVR><GetAll/></DVR>",
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        tv.setText("DvrConfigProbe running… see logcat -s DvrConfigProbe");
        setContentView(tv);

        new Thread(this::runProbes).start();
    }

    public static void probe(String host, int port, String user, String pass) {
        Map<String, String> results = new LinkedHashMap<>();
        for (String body : PROBES) {
            String name = body.replaceAll(".*<([A-Za-z]+)/>.*", "$1");
            String r = post(host, port, user, pass, body);
            Log.i(TAG, "=== " + name + " ===");
            Log.i(TAG, r);
            results.put(name, r);
        }
        try {
            File out = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS), "dvr_probe.txt");
            FileWriter fw = new FileWriter(out);
            for (Map.Entry<String, String> e : results.entrySet()) {
                fw.write("=== " + e.getKey() + " ===\n");
                fw.write(e.getValue());
                fw.write("\n\n");
            }
            fw.close();
            Log.i(TAG, "wrote " + out.getAbsolutePath());
        } catch (IOException e) {
            Log.e(TAG, "write failed", e);
        }
    }

    private void runProbes() {
        DVRApplication app = (DVRApplication) getApplication();
        String host = app.getPreference() != null ? app.getPreference().getHost() : null;
        String portS = app.getPreference() != null ? app.getPreference().getPort() : null;
        String user = app.m_sLastUser;
        String pass = app.m_sLastPass;

        Log.i(TAG, "host=" + host + " port=" + portS + " user=" + user
                + " passLen=" + (pass == null ? 0 : pass.length()));
        if (host == null || portS == null || user == null) {
            Log.e(TAG, "no live DVR session — connect to a DVR first");
            return;
        }
        int port;
        try { port = Integer.parseInt(portS); }
        catch (Exception e) { Log.e(TAG, "bad port: " + portS); return; }

        probe(host, port, user, pass);
    }

    private static String post(String host, int port, String user, String pass, String xml) {
        HttpURLConnection c = null;
        try {
            URL url = new URL("http://" + host + ":" + port + "/dvr/cmd");
            c = (HttpURLConnection) url.openConnection();
            c.setConnectTimeout(5000);
            c.setReadTimeout(8000);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "text/xml");
            c.setRequestProperty("Content-Disposition",
                    "form-data;name=\"datafile\";filename=command.xml");
            String creds = Base64.encodeToString((user + ":" + pass).getBytes(), Base64.NO_WRAP);
            c.setRequestProperty("Authorization", "Basic " + creds);
            byte[] body = xml.getBytes("UTF-8");
            c.setFixedLengthStreamingMode(body.length);
            OutputStream os = c.getOutputStream();
            os.write(body);
            os.close();
            int code = c.getResponseCode();
            java.io.InputStream is = code >= 200 && code < 400
                    ? c.getInputStream() : c.getErrorStream();
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            if (is != null) {
                while ((n = is.read(buf)) > 0) baos.write(buf, 0, n);
                is.close();
            }
            String resp = new String(baos.toByteArray(), "UTF-8");
            return "HTTP " + code + "\n" + resp;
        } catch (Exception e) {
            return "EXCEPTION " + e.getClass().getSimpleName() + ": " + e.getMessage();
        } finally {
            if (c != null) c.disconnect();
        }
    }
}
