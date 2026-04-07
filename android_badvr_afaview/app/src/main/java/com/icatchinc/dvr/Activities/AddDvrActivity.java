package com.icatchinc.dvr.Activities;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.bumptech.glide.Glide;
import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.SiteManager;
import com.icatchinc.dvr.Utilities;

import android.text.InputType;
import android.widget.Toast;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.StringReader;
import java.lang.ref.WeakReference;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

import remotedvr.swiftconnection.Adapters.IPAdapter;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.DVRHosts;

public class AddDvrActivity extends BaseActivity implements View.OnClickListener {
    int mMode;
    int mId;
    String mInsideId;
    AlertDialog mIPDialog;
    IPAdapter mIPAdapter;
    ArrayList<HashMap<String, Object>> mIPName = new ArrayList<>();

    TextView title_tv;
    EditText dvr_name_et;
    EditText dvr_address_et;
    EditText dvr_qr_et;
    EditText user_account_et;
    EditText user_password_et;
    TextView cancel_tv;
    TextView save_tv;
    TextView dvr_qr_tv;
    ImageView dvr_qr_iv;
    ImageView default_connect_checkbox_iv;
    TextView back_tv;
    TextView dvr_site_tv;

    // Phase 3: site assignment
    private SiteManager mSiteManager;
    private int mSelectedSiteId = SiteManager.UNASSIGNED;

    /*andi101+ S scan qrcode with default value*/
    String m_sPortDefault;
    String m_sUserDefault;
    String m_sPasswordDefault;
    /*andi101+ E scan qrcode with default value*/

    ICatchThreadLanSearchIPSend m_searchIPThreadSend = null;
    ICatchThreadLanSearchIPSend m_searchIPThreadSendIPC = null;
    private WorkerHandler mWorkerHandler;
    private boolean isClickedDefaultConnection = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_dvr);
        this.mSiteManager = new SiteManager(this);
        this.initUI();

        // LAN serach IP
        this.m_searchIPThreadSendIPC = new ICatchThreadLanSearchIPSend();
        this.m_searchIPThreadSend = new ICatchThreadLanSearchIPSend();
        this.initLanSearchIPDialog();
        this.loadBundleData();

        if (this.mWorkerHandler == null) {
            HandlerThread handlerThread = new HandlerThread("AddDvrActivity");
            handlerThread.start();
            this.mWorkerHandler = new WorkerHandler(AddDvrActivity.this, handlerThread.getLooper());
        }
    }

    protected void loadBundleData() {
        Bundle bundle = getIntent().getExtras();
        if (bundle == null)
            return;

        mMode = bundle.getInt(Meta.DVRHOSTS_MODE_KEY);
        mInsideId = bundle.getString(DVRHosts.DVR.INSIDE_ID);
        switch (mMode) {
            case DVRHosts.UPDATE: {
                this.title_tv.setText(this.getString(R.string.ID_NAVBAR_CONN_EDIT));
                this.mId = bundle.getInt(DVRHosts.DVR._ID);
                this.dvr_name_et.setText(bundle.getString(DVRHosts.DVR.NAME));
                this.dvr_address_et.setText(bundle.getString(DVRHosts.DVR.HOST));
                this.dvr_qr_et.setText(bundle.getString(DVRHosts.DVR.PORT));
                this.user_account_et.setText(bundle.getString(DVRHosts.DVR.USER));
                this.user_password_et.setText(bundle.getString(DVRHosts.DVR.PASSWORD));

                this.mSelectedSiteId = this.mSiteManager.getDeviceSiteId(this.mId);
                this.updateSiteLabel();

                if (Utilities.getDefaultConnectionInfo(this) != null) {
                    Bundle defaultConnectionInfo = Utilities.getDefaultConnectionInfo(this);
                    String idForDefaultConnectionInfo = defaultConnectionInfo.getString(DVRHosts.DVR._ID);
                    if (idForDefaultConnectionInfo.equals(String.valueOf(mId))) {
                        this.isClickedDefaultConnection = true;
                        Glide.with(this).load(R.drawable.checkbox_on).into(this.default_connect_checkbox_iv);
                    }
                }

//                /*Andi109+ S Onvif*/
//                int selected = DeviceType.DVR.getId();
//                String sMethod = null;
//                try {
//                    sMethod = bundle.getString(DVRHosts.DVR.TYPE);
//                    if (null != sMethod && sMethod.length() != 0) {
//                        DeviceType type = DeviceType.fromString(sMethod);
//                        switch (type) {
//                            case DVR:
//                            case ONVIF:
//                                selected = type.getId();
//                                break;
//                        }
//                    }
//                } catch (NullPointerException e) {
//                    Log.e(TAG, "[Load] NullPointerException, sMethod= " + sMethod);
//                }
//                mMethod.setSelection(selected);
                break;
            }

            case DVRHosts.ADD:
                this.title_tv.setText(this.getString(R.string.ID_NAVBAR_CONN_ADD));
                break;
        }
    }

    /*Andi124+ S LAN search IP*/
    public void initLanSearchIPDialog() {
        initializeIPLanSearchItem();

        mIPDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.ipsearch)
                .setAdapter(mIPAdapter, null)
                .setNeutralButton(R.string.ok, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        String sIPSelection = mIPAdapter.getIPSelection();
                        int nPortSelection = mIPAdapter.getPortSelection();

                        Log.d(TAG, "search IP= " + sIPSelection + ", port= " + nPortSelection);
                        setDefaultPortHostPass(sIPSelection);

                        String type = mIPAdapter.getTypeSelection();
//                        if (type.length() > 0 && !type.equals("DVR"))
//                            mMethod.setSelection(1);
                    }
                })
                .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();

                        if (null != m_searchIPThreadSend) {
                            m_searchIPThreadSend.doStopThread();
                            m_searchIPThreadSend.cancel(true);
                            m_searchIPThreadSend = null;
                        }
                        if (null != m_searchIPThreadSendIPC) {
                            m_searchIPThreadSendIPC.doStopThread();
                            m_searchIPThreadSendIPC.cancel(true);
                            m_searchIPThreadSendIPC = null;
                        }
                    }
                })
                .create();
    }

    /*andi101+ S scan qrcode with default value*/
    private void setDefaultPortHostPass(String host) {
        Log.d(TAG, "host: " + host);
        Log.d(TAG, "port: " + m_sPortDefault);
        Log.d(TAG, "user: " + m_sUserDefault);
        Log.d(TAG, "password: " + m_sPasswordDefault);

//        mHost.setText(host);
//        mPort.setText(m_sPortDefault);
//        mUser.setText(m_sUserDefault);
//        mPassword.setText(m_sPasswordDefault);
    }

    private void initializeIPLanSearchItem() {
        // initialize adapter
        mIPAdapter = new IPAdapter(this,
                mIPName,
                R.layout.listview_row_ip,
                new String[]{IPAdapter.NAME,
                        IPAdapter.ID},
                new int[]{R.id.ip_name, 0});
    }

    public void doSearchLanDVR(View vLabel) {
        Log.d(TAG, "Do Search Lan IP");
        mIPAdapter.clear();
        mIPName.clear();
        mIPAdapter.notifyDataSetChanged();
        if (null == m_searchIPThreadSend) m_searchIPThreadSend = new ICatchThreadLanSearchIPSend();
        try {
            m_searchIPThreadSend.execute("DVR");
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.d(TAG, "Start multicast");
        if (null != mIPDialog) mIPDialog.show();
    }

    public void doSearchLanIP(View vLabel) {
        Log.d(TAG, "Do Search Lan IP");
        mIPAdapter.clear();
        mIPName.clear();
        mIPAdapter.notifyDataSetChanged();
        if (null == m_searchIPThreadSendIPC)
            m_searchIPThreadSendIPC = new ICatchThreadLanSearchIPSend();
        try {
            m_searchIPThreadSendIPC.execute("NetworkVideoTransmitter");
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.d(TAG, "Start multicast");
        if (null != mIPDialog) mIPDialog.show();
    }

    private void initUI() {
        this.title_tv = this.findViewById(R.id.title_tv);
        this.dvr_name_et = this.findViewById(R.id.dvr_name_et);
        this.dvr_address_et = this.findViewById(R.id.dvr_address_et);
        this.dvr_qr_et = this.findViewById(R.id.dvr_port_et);
        this.user_account_et = this.findViewById(R.id.user_account_et);
        this.user_password_et = this.findViewById(R.id.user_password_et);
        this.default_connect_checkbox_iv = this.findViewById(R.id.default_connect_checkbox_iv);
        this.default_connect_checkbox_iv.setOnClickListener(this);
        this.cancel_tv = this.findViewById(R.id.cancel_tv);
        this.cancel_tv.setOnClickListener(this);
        this.save_tv = this.findViewById(R.id.save_tv);
        this.save_tv.setOnClickListener(this);
        this.dvr_qr_iv = this.findViewById(R.id.dvr_qr_iv);
        this.dvr_qr_iv.setOnClickListener(this);
        this.back_tv = this.findViewById(R.id.back_tv);
        this.back_tv.setOnClickListener(this);
        this.dvr_site_tv = this.findViewById(R.id.dvr_site_tv);
        if (this.dvr_site_tv != null) {
            this.dvr_site_tv.setOnClickListener(this);
        }
        this.updateSiteLabel();
    }

    private void updateSiteLabel() {
        if (this.dvr_site_tv == null) return;
        if (this.mSelectedSiteId == SiteManager.UNASSIGNED) {
            this.dvr_site_tv.setText(getString(R.string.site_unassigned));
            return;
        }
        for (SiteManager.Site s : this.mSiteManager.getSites()) {
            if (s.id == this.mSelectedSiteId) {
                this.dvr_site_tv.setText(s.name);
                return;
            }
        }
        // Fallback if stale id
        this.mSelectedSiteId = SiteManager.UNASSIGNED;
        this.dvr_site_tv.setText(getString(R.string.site_unassigned));
    }

    private void showSitePickerDialog() {
        final java.util.List<SiteManager.Site> sites = this.mSiteManager.getSites();
        // Items: [0] Unassigned, [1..n] sites, [n+1] Create new
        final String[] items = new String[sites.size() + 2];
        items[0] = getString(R.string.site_unassigned);
        for (int i = 0; i < sites.size(); i++) {
            items[i + 1] = sites.get(i).name;
        }
        items[items.length - 1] = getString(R.string.site_create_new);

        int checkedIndex = 0;
        if (this.mSelectedSiteId != SiteManager.UNASSIGNED) {
            for (int i = 0; i < sites.size(); i++) {
                if (sites.get(i).id == this.mSelectedSiteId) {
                    checkedIndex = i + 1;
                    break;
                }
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.site_assign_title))
                .setSingleChoiceItems(items, checkedIndex, (dialog, which) -> {
                    if (which == 0) {
                        this.mSelectedSiteId = SiteManager.UNASSIGNED;
                        this.updateSiteLabel();
                        dialog.dismiss();
                    } else if (which == items.length - 1) {
                        dialog.dismiss();
                        this.showCreateSiteDialog();
                    } else {
                        this.mSelectedSiteId = sites.get(which - 1).id;
                        this.updateSiteLabel();
                        dialog.dismiss();
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void showCreateSiteDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(getString(R.string.site_name_hint));

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.site_add_title))
                .setView(input)
                .setPositiveButton(getString(R.string.ok), (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, getString(R.string.site_name_empty), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    SiteManager.Site created = this.mSiteManager.addSite(name);
                    this.mSelectedSiteId = created.id;
                    this.updateSiteLabel();
                    Toast.makeText(this,
                            getString(R.string.site_added, created.name),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private boolean saveDvrToDatabase() {
        if (this.dvr_name_et.getText().toString().isEmpty()
                || this.dvr_address_et.getText().toString().isEmpty()
                || this.dvr_qr_et.getText().toString().isEmpty()
                || this.user_account_et.getText().toString().isEmpty()
                || this.user_password_et.getText().toString().isEmpty()) {
            this.showErrorAlert();
            return false;
        }

        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        Uri uri = ((DVRApplication) getApplication()).getURI();
        if (mMode == DVRHosts.ADD) {
            Uri newUri = getContentResolver().insert(uri, genDateBaseContentItem(this.getSaveBundle()));
            if (newUri != null) {
                try {
                    long newId = ContentUris.parseId(newUri);
                    this.mSiteManager.assignDeviceToSite(newId, this.mSelectedSiteId);
                    com.icatchinc.dvr.sync.DeviceSyncManager.onLocalDeviceChanged(this, newId);
                    // Email-pipeline: generate + upload per-DVR secret for push-email routing.
                    try {
                        com.icatchinc.dvr.DvrSecretManager.getOrCreateSecret(
                                this, null,
                                this.dvr_address_et.getText().toString(),
                                this.dvr_qr_et.getText().toString());
                    } catch (Throwable t) {
                        Log.e(TAG, "[dvr_secret] " + t);
                    }
                } catch (NumberFormatException | UnsupportedOperationException e) {
                    Log.e(TAG, "parse inserted dvr id failed: " + e);
                }
            }
        } else if (mMode == DVRHosts.UPDATE) {
            Uri _uri = ContentUris.withAppendedId(uri, mId);
            getContentResolver().update(_uri, genDateBaseContentItem(this.getSaveBundle()), null, null);
            this.mSiteManager.assignDeviceToSite(this.mId, this.mSelectedSiteId);
            com.icatchinc.dvr.sync.DeviceSyncManager.onLocalDeviceChanged(this, this.mId);
        }

        if (this.isClickedDefaultConnection) {
            Cursor cursor = this.getContentResolver().query(((DVRApplication)this.getApplication()).getURI(), null, null, null, null);
            if (cursor != null) {
                while (cursor.moveToNext())
                {
                    String host = cursor.getString(3);
                    String port = cursor.getString(4);
                    if (host.equals(this.dvr_address_et.getText().toString())
                        && port.equals(this.dvr_qr_et.getText().toString())) {
                        Bundle defaultConnectionInfo = this.getSaveBundle();
                        int _id = cursor.getInt(cursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));
                        defaultConnectionInfo.putString(DVRHosts.DVR._ID, Integer.toString(_id));
                        Utilities.saveDefaultConnectionInfo(this, defaultConnectionInfo);
                        break;
                    }
                }
//                cursor.close();
            }
        }
        else {
            if (Utilities.getDefaultConnectionInfo(this) != null) {
                Bundle defaultConnectionInfo = Utilities.getDefaultConnectionInfo(this);
                String host = defaultConnectionInfo.getString(DVRHosts.DVR.HOST);
                String port = defaultConnectionInfo.getString(DVRHosts.DVR.PORT);
                if (host != null && host.equals(this.dvr_address_et.getText().toString())
                        && port != null && port.equals(this.dvr_qr_et.getText().toString())) {
                    Utilities.deleteDefaultConnectionInfo(this);
                }
            }
        }

        //Andi124+ LAN search IP
        if (m_searchIPThreadSend != null) m_searchIPThreadSend.doStopThread();
        if (m_searchIPThreadSendIPC != null) m_searchIPThreadSendIPC.doStopThread();
        return true;
    }

    private void showPushEmailSetupDialog() {
        String email;
        try {
            email = com.icatchinc.dvr.DvrSecretManager.buildEmailAddress(
                    this, null,
                    this.dvr_address_et.getText().toString(),
                    this.dvr_qr_et.getText().toString());
        } catch (Throwable t) {
            Log.e(TAG, "[push_email_dialog] " + t);
            finish();
            return;
        }
        final String finalEmail = email;
        String msg = getString(R.string.push_email_dialog_msg) + "\n\n" + email
                + "\n\n" + getString(R.string.push_email_hint);
        new AlertDialog.Builder(this)
                .setTitle(R.string.push_email_dialog_title)
                .setMessage(msg)
                .setCancelable(false)
                .setPositiveButton(R.string.push_email_copy, (d, w) -> {
                    android.content.ClipboardManager cm = (android.content.ClipboardManager)
                            getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("dvr push email", finalEmail));
                        Toast.makeText(this, R.string.push_email_copied, Toast.LENGTH_SHORT).show();
                    }
                    finish();
                })
                .setNegativeButton(R.string.push_email_later, (d, w) -> finish())
                .show();
    }

    protected void showErrorAlert() {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setTitle(getResources().getString(R.string.error));
        dialog.setMessage(getResources().getString(R.string.msg_empty_dvr_info_field));
        dialog.setNeutralButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int arg1) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    protected ContentValues genDateBaseContentItem(Bundle bundle) {
        ContentValues values = new ContentValues();
        values.put(DVRHosts.DVR.INSIDE_ID, bundle.getString(DVRHosts.DVR.INSIDE_ID));
        values.put(DVRHosts.DVR.NAME, bundle.getString(DVRHosts.DVR.NAME));
        values.put(DVRHosts.DVR.HOST, bundle.getString(DVRHosts.DVR.HOST));
        values.put(DVRHosts.DVR.PORT, bundle.getString(DVRHosts.DVR.PORT));
        values.put(DVRHosts.DVR.USER, bundle.getString(DVRHosts.DVR.USER));
        values.put(DVRHosts.DVR.PASSWORD, bundle.getString(DVRHosts.DVR.PASSWORD));
        //Andi109+ Onvif
//        values.put(DVRHosts.DVR.TYPE, bundle.getString(DVRHosts.DVR.TYPE));
//        values.put(DVRHosts.DVR.UUID, bundle.getString(DVRHosts.DVR.UUID));
        return values;
    }

    protected Bundle getSaveBundle() {
        Bundle bundle = new Bundle();
        bundle.putString(DVRHosts.DVR.INSIDE_ID, String.valueOf(this.mInsideId));
        bundle.putString(DVRHosts.DVR.NAME, this.dvr_name_et.getText().toString());
        bundle.putString(DVRHosts.DVR.HOST, this.dvr_address_et.getText().toString());
        bundle.putString(DVRHosts.DVR.PORT, this.dvr_qr_et.getText().toString());
        bundle.putString(DVRHosts.DVR.USER, this.user_account_et.getText().toString());
        bundle.putString(DVRHosts.DVR.PASSWORD, this.user_password_et.getText().toString());
        /*Andi109+ S Onvif*/
//        Log.d(TAG, "..................= " + mMethod.getSelectedItem().toString());
//        bundle.putString(DVRHosts.DVR.TYPE, mMethod.getSelectedItem().toString());
        /*Andi109+ E Onvif*/
//        bundle.putString(DVRHosts.DVR.UUID, "");
        return bundle;
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.cancel_tv:
            case R.id.back_tv:
                this.finish();
                break;
            case R.id.save_tv:
                if (this.saveDvrToDatabase()) {
                    if (mMode == DVRHosts.ADD) {
                        showPushEmailSetupDialog();
                    } else {
                        this.finish();
                    }
                }
                break;
            case R.id.dvr_site_tv:
                this.showSitePickerDialog();
                break;
            case R.id.dvr_qr_iv:
                Intent intent = new Intent(this, MyScanQRcodeActivity.class);
                this.startActivityForResult(intent, Meta.GOT_QRCODE_RESULT_REQUEST);
                break;
            case R.id.default_connect_checkbox_iv:
                this.isClickedDefaultConnection = !this.isClickedDefaultConnection;
                if (this.isClickedDefaultConnection) {
                    Glide.with(this).load(R.drawable.checkbox_on).into(this.default_connect_checkbox_iv);
                }
                else {
                    Glide.with(this).load(R.drawable.checkbox_off).into(this.default_connect_checkbox_iv);
                }
                break;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case Meta.GOT_QRCODE_RESULT_REQUEST:
                if (data != null && data.getStringExtra(Meta.GOT_QRCODE_RESULT_KEY) != null
                        && !data.getStringExtra(Meta.GOT_QRCODE_RESULT_KEY).isEmpty()) {
                    if (this.dvr_address_et != null) {
                        this.dvr_address_et.setText(data.getStringExtra(Meta.GOT_QRCODE_RESULT_KEY));
                    }
                }
                break;
        }
    }

    /*Andi127+ S Lan Search IP*/
    private static class WorkerHandler extends Handler {
        private WeakReference<AddDvrActivity> mAddDvrActivity;

        WorkerHandler(AddDvrActivity addDvrActivity, Looper looper) {
            super(looper);
            mAddDvrActivity = new WeakReference<>(addDvrActivity);
        }

        @Override
        public void handleMessage(Message msg) {
            final AddDvrActivity addDvrActivity = mAddDvrActivity.get();

            switch (msg.what) {
                case Meta.ADD_ITEM_MESSAGE:
                    ICatchIPStruct sIP = (ICatchIPStruct) msg.obj;
                    if (!addDvrActivity.mIPAdapter.isDuplicates(sIP.m_sIP)) {
                        HashMap<String, Object> item = new HashMap<String, Object>();
                        int nIndex = addDvrActivity.mIPAdapter.getCount();
                        item.put(IPAdapter.NAME, sIP.m_sIP);
                        item.put(IPAdapter.PORT, sIP.m_nPort);
                        item.put(IPAdapter.TYPE, sIP.m_sType);
                        item.put(IPAdapter.ID, nIndex);
                        addDvrActivity.mIPAdapter.addItem(nIndex);
                        addDvrActivity.mIPName.add(item);
                        addDvrActivity.mIPAdapter.notifyDataSetChanged();
                    }
                    break;
            }
        }
    }

    private static class ICatchThreadLanSearchIPSend extends AsyncTask<String, Void, Boolean> {
        final public int m_nTimeout = 300000;    //socket time out = 300 seconds
        public Boolean m_bStopThread = false;
        DatagramSocket m_udpSocket = null;
        final String m_sEnv = "http://www.w3.org/2003/05/soap-envelope";
        final String m_sWsaAddr = "http://schemas.xmlsoap.org/ws/2004/08/addressing";
        final String m_sWsdd = "http://schemas.xmlsoap.org/ws/2005/04/discovery";
        final String m_sProbe = "http://schemas.xmlsoap.org/ws/2005/04/discovery/Probe";
        final String m_sDVRPrefix = "i";
        final String m_sIPCPrefix = "dn";
        final String m_sIPCPrefix2 = "dn2";
        final String m_sDVRURL = "http://i-dvr.net";
        final String m_sIPCURL = "http://www.onvif.org/ver10/network/wsdl";

        public void doStopThread() {
            try {
                Log.i(TAG, "doStopThread ICatchThreadLanSearchIPSend");
                if (null != m_udpSocket && !m_udpSocket.isClosed())
                    m_udpSocket.close();
                m_bStopThread = true;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        //return http://ip:port
        private ICatchIPStruct ParseDiscoveryIsItDVR(String sMess, String sDefAddress) {
            boolean bIsICatchDevice = false;
            String sType = "";

            try {
                //init the xml parser
                XmlPullParserFactory xmlparser = XmlPullParserFactory.newInstance();
                xmlparser.setNamespaceAware(true);
                XmlPullParser xpp = xmlparser.newPullParser();

                //bind input with parser
                xpp.setInput(new StringReader(sMess));
                //xpp.setInput(stream, null);

                //parsing... loop
                int eventType = xpp.getEventType();
                String sToken = "";
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_DOCUMENT) {
                        Log.i("Start document ", "start");
                    } else if (eventType == XmlPullParser.END_DOCUMENT) {
                        Log.i("End document ", "end");
                    } else if (eventType == XmlPullParser.START_TAG) {
                        Log.i("Start tag ", xpp.getName());
                        sToken = xpp.getName();

                        //Identifier
                        if (0 == sToken.compareTo("Envelope")) {
                            String sIdentifierDVR = xpp.getNamespace(m_sDVRPrefix);
                            if (null != sIdentifierDVR && !sIdentifierDVR.isEmpty() && !sIdentifierDVR.equals("") && sIdentifierDVR.equals(m_sDVRURL)) {
                                bIsICatchDevice = true;
                                sType = "DVR";
                            }
                            String sIdentifierIPC = xpp.getNamespace(m_sIPCPrefix);
                            sIdentifierIPC = (null == sIdentifierIPC || sIdentifierIPC.isEmpty()) ? xpp.getNamespace(m_sIPCPrefix2) : sIdentifierIPC;
                            //IPCAM
                            if (null != sIdentifierIPC && !sIdentifierIPC.isEmpty() && !sIdentifierIPC.equals("") && sIdentifierIPC.equals(m_sIPCURL)) {
                                bIsICatchDevice = true;
                                sType = "NetworkVideoTransmitter";
                            }
                        }
                    } else if (eventType == XmlPullParser.END_TAG) {
                        Log.i("End tag ", xpp.getName());
                        sToken = "";
                    } else if (eventType == XmlPullParser.TEXT) {
                        Log.i("Content ", xpp.getText());
                        if (0 == sToken.compareTo("XAddrs") && bIsICatchDevice) {
                            //return xpp.getText();
                            URL aURL = new URL(xpp.getText());
                            return new ICatchIPStruct(aURL.getHost(), aURL.getPort(), sType);
                        }
                    }

                    //next token
                    eventType = xpp.next();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (bIsICatchDevice && sType.equals("NetworkVideoTransmitter")) {
                //return new ICatchIPStruct(sDefAddress, 80, "MAYBE_ONVIF");
                return new ICatchIPStruct(sDefAddress, 80, "NetworkVideoTransmitter");
            }
            return new ICatchIPStruct("", -1, "NONE");
        }

        protected Boolean doInBackground(String... sType) {
            //multicast has problem, change to ping by above, and limit per thread
            Log.i(TAG, "Start multicast UDP inside thread");
            String message;
            try {
                int nPort = 3702;
                m_udpSocket = new DatagramSocket(nPort);

                //InetAddress addr = InetAddress.getByName(sSubnet[0]);
                byte[] buf = new byte[16 * 1024];
                byte[] bufSend = new byte[1024];
                //3D279D82-B457-4609-BE0A-4210C8A888C3
                String sPrefix = (sType[0].equals("DVR")) ? m_sDVRPrefix : m_sIPCPrefix;
                String sUrl = (sType[0].equals("DVR")) ? m_sDVRURL : sType[0];
                String sSend = "<?xml version=\"1.0\" encoding=\"UTF-8\" ?><soap-env:Envelope xmlns:soap-env=\"" + m_sEnv + "\" xmlns:wsa=\"" + m_sWsaAddr + "\" xmlns:wsdd=\"" + m_sWsdd + "\" xmlns:" + sPrefix + "=\"" + sType[0] + "\"><soap-env:Header><wsa:Action>" + m_sProbe + "</wsa:Action><wsa:MessageID>uuid:" + UUID.randomUUID().toString() + "</wsa:MessageID><wsa:To>urn:schemas-xmlsoap-org:ws:2005:04:discovery</wsa:To></soap-env:Header><soap-env:Body><wsdd:Probe><wsdd:Types>" + sPrefix + ":" + sUrl + "</wsdd:Types><wsdd:Scopes></wsdd:Scopes></wsdd:Probe></soap-env:Body></soap-env:Envelope>";
                bufSend = sSend.getBytes();
                DatagramPacket send = new DatagramPacket(bufSend, bufSend.length, InetAddress.getByName("239.255.255.250"), nPort);
                DatagramPacket recv = new DatagramPacket(buf, buf.length);

                //do xml parser

                //recv.setAddress(InetAddress.);
                //recv.setAddress(InetAddress.getByName("239.255.255.250"));
                //recv.setPort(nPort);
                m_udpSocket.setBroadcast(true);
                m_udpSocket.setReuseAddress(true);
                m_udpSocket.send(send);

                m_udpSocket.setSoTimeout(m_nTimeout);

                while (!m_bStopThread) {
                    m_udpSocket.receive(recv);
                    message = new String(recv.getData());
                    //Log.i(TAG, "recv udp "+sType[0]+ message);
                    Log.i(TAG, "recv udp " + sType[0] + " from=" + recv.getAddress() + " port " + recv.getPort());

                    if (m_bStopThread) {
                        break;
                    }

                    if (message.length() > 0) {
                        ICatchIPStruct sIP = ParseDiscoveryIsItDVR(message, recv.getAddress().toString().substring(1));
                        if (null != sIP.m_sIP && !sIP.m_sIP.equals("") && sIP.m_nPort != -1 && sIP.m_sType.equals(sType[0])) {
                            //add Item
//                            Message msg = mWorkerHandler.obtainMessage();
//                            msg.what = Meta.ADD_ITEM_MESSAGE;
//                            msg.obj = sIP;
//                            mWorkerHandler.sendMessage(msg);
                        }
                    }
                }
                //udpSocket.leaveGroup(addr);
                if (null != m_udpSocket && !m_udpSocket.isClosed())
                    m_udpSocket.close();
                Log.i(TAG, "send Thread closed");
            } catch (Exception e) {
                message = "ERROR " + e.toString();
                Log.e(TAG, message);
                if (null != m_udpSocket && !m_udpSocket.isClosed())
                    m_udpSocket.close();
            }
            return null;
        }
    }

    private static class ICatchIPStruct {
        ICatchIPStruct(String sIP, int nPort, String sType) {
            m_sIP = sIP;
            m_nPort = nPort;
            m_sType = sType;
        }

        public String m_sIP;
        public int m_nPort;
        public String m_sType;
    }
}
