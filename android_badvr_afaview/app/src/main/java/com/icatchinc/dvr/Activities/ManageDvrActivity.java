package com.icatchinc.dvr.Activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Adapters.DvrAdapter;
import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.SiteManager;
import com.icatchinc.dvr.Utilities;

import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.DVRHosts;
import uk.co.samuelwall.materialtaptargetprompt.MaterialTapTargetPrompt;


public class ManageDvrActivity extends BaseActivity implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    public int mSelectedRow = -1;
    private boolean isOnControlState = false;
    private boolean isOnSettingNotify = false;
    private boolean isLongPressDragEnabled = false;
    private boolean isItemViewSwipeEnabled = false;
    private boolean isEditing = false;

    TextView title_tv;
    TextView back_tv;
    ImageButton back_ib;
    ImageView notify_iv;
    ImageView control_iv;
    TextView hide_notify_tv;
    TextView hide_tv;
    EditText search_et;
    RecyclerView dvr_rv;
    ImageButton add_ib;
    ImageButton edit_ib;
    ImageButton arrange_ib;
    TextView arrange_tv;
    ImageButton connect_ib;
    LinearLayout action_ll;
    TextView finish_arrange_tv;
    ImageView top_right_actions_iv;
    LinearLayout top_right_actions_ll;
    LinearLayout top_right_actions_notify_ll;
    TextView dvr_name_tv;

    private DvrAdapter mDvrAdapter;

    // Phase 3: Multi-site management
    private SiteManager mSiteManager;
    private int mCurrentSiteFilter = SiteManager.ALL_SITES;
    TextView site_filter_tv;
    TextView site_manage_tv;
    TextView notif_settings_tv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_dvr);
        this.initUI();
    }

    private void initUI() {
        this.title_tv = this.findViewById(R.id.title_tv);
        this.top_right_actions_iv = this.findViewById(R.id.top_right_actions_iv);
        this.top_right_actions_ll = this.findViewById(R.id.top_right_actions_ll);
        this.top_right_actions_notify_ll = this.findViewById(R.id.top_right_actions_notify_ll);

        this.back_tv = this.findViewById(R.id.back_tv);
        switch (getResources().getInteger(R.integer.returnButtonStyle)) {
            case 0:
            case 1:
                this.back_tv.setOnClickListener(this);
                break;


//                this.back_tv.setVisibility(View.INVISIBLE);
//
//                this.back_ib = this.findViewById(R.id.back_ib);
//                this.back_ib.setOnClickListener(this);
//                this.back_ib.setVisibility(View.VISIBLE);
//                break;
        }

        if (getResources().getBoolean(R.bool.isOnCustomRemoteIR)) {
            this.top_right_actions_iv.setVisibility(View.VISIBLE);
            this.top_right_actions_ll.setVisibility(View.VISIBLE);
        }

        this.notify_iv = this.findViewById(R.id.notify_iv);
        this.notify_iv.setOnClickListener(this);
        this.control_iv = this.findViewById(R.id.control_iv);
        this.control_iv.setOnClickListener(this);
        this.hide_notify_tv = this.findViewById(R.id.hide_notify_tv);
        this.hide_notify_tv.setOnClickListener(this);
        this.hide_tv = this.findViewById(R.id.hide_tv);
        this.hide_tv.setOnClickListener(this);
        this.search_et = this.findViewById(R.id.search_et);
        this.add_ib = this.findViewById(R.id.add_ib);
        this.add_ib.setOnClickListener(this);
        this.edit_ib = this.findViewById(R.id.edit_ib);
        this.edit_ib.setOnClickListener(this);
        this.arrange_ib = this.findViewById(R.id.arrange_ib);
        this.arrange_ib.setOnClickListener(this);
        this.arrange_tv = this.findViewById(R.id.arrange_tv);
        this.connect_ib = this.findViewById(R.id.connect_ib);
        this.connect_ib.setOnClickListener(this);
        this.dvr_name_tv = this.findViewById(R.id.dvr_name_tv);
        this.finish_arrange_tv = this.findViewById(R.id.finish_arrange_tv);
        this.finish_arrange_tv.setOnClickListener(this);
        this.action_ll = this.findViewById(R.id.action_ll);

        // Phase 3: Site filter setup
        this.mSiteManager = new SiteManager(this);
        this.mCurrentSiteFilter = this.mSiteManager.getLastSiteId();
        this.site_filter_tv = this.findViewById(R.id.site_filter_tv);
        this.site_manage_tv = this.findViewById(R.id.site_manage_tv);
        if (this.site_filter_tv != null) {
            updateSiteFilterLabel();
            this.site_filter_tv.setOnClickListener(this);
        }
        if (this.site_manage_tv != null) {
            this.site_manage_tv.setOnClickListener(this);
        }
        this.notif_settings_tv = this.findViewById(R.id.notif_settings_tv);
        if (this.notif_settings_tv != null) {
            this.notif_settings_tv.setOnClickListener(this);
        }

        this.dvr_rv = this.findViewById(R.id.dvr_rv);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        this.dvr_rv.setLayoutManager(layoutManager);
        final Cursor cursor = this.getContentResolver().query(
                ((DVRApplication)this.getApplication()).getURI(),
                null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
        this.mDvrAdapter = new DvrAdapter(cursor, this, this, this);
        this.mDvrAdapter.swapCursor(cursor);
        this.mDvrAdapter.setSiteManager(this.mSiteManager);
        this.mDvrAdapter.setSiteFilter(this.mCurrentSiteFilter);
        this.dvr_rv.setAdapter(this.mDvrAdapter);
//        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(this, DividerItemDecoration.VERTICAL);
//        dividerItemDecoration.setDrawable(Objects.requireNonNull(this.getDrawable(R.drawable.drawable_dvr_divider_item_decoration)));
//        this.dvr_rv.addItemDecoration(dividerItemDecoration);

        ItemTouchHelper.SimpleCallback simpleItemTouchCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT /*| ItemTouchHelper.RIGHT*/) {
            @Override
            public boolean isLongPressDragEnabled() {
                return isLongPressDragEnabled;
            }

            @Override
            public boolean isItemViewSwipeEnabled() {
                return isItemViewSwipeEnabled;
            }

            @Override
            public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                int dragFlags = ItemTouchHelper.UP | ItemTouchHelper.DOWN;
                int swipeFlags = ItemTouchHelper.START | ItemTouchHelper.END;
                return makeMovementFlags(dragFlags, swipeFlags);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return mDvrAdapter.onItemMove(recyclerView, viewHolder, target);
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                mDvrAdapter.onItemSwipe(viewHolder, direction);
            }
        };
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleItemTouchCallback);
        itemTouchHelper.attachToRecyclerView(this.dvr_rv);

        // Debug: auto-connect first DVR for phase-1 testing (no-video mode)
        if (cursor != null && cursor.getCount() > 0) {
            this.dvr_rv.postDelayed(() -> {
                if (this.mSelectedRow < 0) {
                    this.mSelectedRow = 0;
                    this.mDvrAdapter.setSelectedRow(0);
                    handleConnectDvrFunction();
                }
            }, 500);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case Meta.GO_TO_ADD_DVR_ACTIVITY_REQUEST:
                    if (this.mDvrAdapter != null) {
                        final Cursor cursor = this.getContentResolver().query(
                                ((DVRApplication)this.getApplication()).getURI(),
                                null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
                        this.mDvrAdapter.swapCursor(cursor);
                    }
                    break;
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        // Only if you need to restore open/close state when
        // the orientation is changed
        if (this.mDvrAdapter != null) {
            this.mDvrAdapter.saveStates(outState);
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);

        // Only if you need to restore open/close state when
        // the orientation is changed
        if (this.mDvrAdapter != null) {
            this.mDvrAdapter.restoreStates(savedInstanceState);
        }
    }

    public void clearSelectedStatus() {
        this.mSelectedRow = -1;
        this.dvr_name_tv.setText("");
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.back_tv:
            case R.id.back_ib:
                this.finish();
                break;
            case R.id.notify_iv:
                this.top_right_actions_ll.setVisibility(View.INVISIBLE);
                this.top_right_actions_notify_ll.setVisibility(View.INVISIBLE);
                this.top_right_actions_iv.setVisibility(View.INVISIBLE);
                this.hide_tv.setVisibility(View.VISIBLE);

                this.isOnSettingNotify = true;
                this.mDvrAdapter.setOnSettingNotify(true);
                break;
            case R.id.control_iv:
                this.top_right_actions_ll.setVisibility(View.INVISIBLE);
                this.top_right_actions_notify_ll.setVisibility(View.INVISIBLE);
                this.top_right_actions_iv.setVisibility(View.INVISIBLE);
                this.hide_tv.setVisibility(View.VISIBLE);

                this.isOnControlState = true;
                this.mDvrAdapter.setOnControlState(true);
                break;
            case R.id.hide_notify_tv:
            case R.id.hide_tv:
                this.top_right_actions_ll.setVisibility(View.VISIBLE);
                this.top_right_actions_notify_ll.setVisibility(View.INVISIBLE);
                this.top_right_actions_iv.setVisibility(View.VISIBLE);
                this.hide_tv.setVisibility(View.INVISIBLE);

                if (this.isOnSettingNotify) {
                    this.isOnSettingNotify = false;
                    this.mDvrAdapter.setOnSettingNotify(false);
                }

                if (this.isOnControlState) {
                    this.isOnControlState = false;
                    this.mDvrAdapter.setOnControlState(false);
                }
                break;
            case R.id.add_ib: {
                if (getResources().getBoolean(R.bool.showPromptText)
                        && Utilities.getPromptTextSwitch(this)) {
                    View rootView = this.findViewById(android.R.id.content).getRootView();
                    new MaterialTapTargetPrompt.Builder(this)
                            .setTarget(v)
                            .setClipToView(rootView)
                            .setPrimaryText(this.getString(R.string.ID_PROMPT_ADD_DVR))
                            .setSecondaryText(this.getString(R.string.ID_PROMPT_ADD_DVR_DETAIL))
                            .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                @Override
                                @android.annotation.SuppressLint("NonConstantResourceId")
                                public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                    if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                        ManageDvrActivity.this.handleAddDvrFunction();
                                    }
                                }
                            })
                            .show();
                }
                else {
                    ManageDvrActivity.this.handleAddDvrFunction();
                }
                break;
            }
            case R.id.edit_ib: {
                if (getResources().getBoolean(R.bool.showPromptText)
                        && Utilities.getPromptTextSwitch(this)) {
                    View rootView = this.findViewById(android.R.id.content).getRootView();
                    new MaterialTapTargetPrompt.Builder(this)
                            .setTarget(v)
                            .setClipToView(rootView)
                            .setPrimaryText(this.getString(R.string.ID_PROMPT_EDIT_DVR))
                            .setSecondaryText(this.getString(R.string.ID_PROMPT_EDIT_DVR_DETAIL))
                            .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                @Override
                                @android.annotation.SuppressLint("NonConstantResourceId")
                                public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                    if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                        ManageDvrActivity.this.handleEditDvrFunction();
                                    }
                                }
                            })
                            .show();
                }
                else {
                    ManageDvrActivity.this.handleEditDvrFunction();
                }
                break;
            }
            case R.id.arrange_ib: {
                if (getResources().getBoolean(R.bool.showPromptText)
                        && Utilities.getPromptTextSwitch(this)) {
                    View rootView = this.findViewById(android.R.id.content).getRootView();
                    new MaterialTapTargetPrompt.Builder(this)
                            .setTarget(v)
                            .setClipToView(rootView)
                            .setPrimaryText(this.getString(R.string.ID_PROMPT_ARRANGE_DVR))
                            .setSecondaryText(this.getString(R.string.ID_PROMPT_ARRANGE_DVR_DETAIL))
                            .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                @Override
                                @android.annotation.SuppressLint("NonConstantResourceId")
                                public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                    if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                        ManageDvrActivity.this.handleArrangeDvrFunction();
                                    }
                                }
                            })
                            .show();
                }
                else {
                    ManageDvrActivity.this.handleArrangeDvrFunction();
                }
                break;
            }
            case R.id.finish_arrange_tv: {
                this.action_ll.setVisibility(View.VISIBLE);
                this.finish_arrange_tv.setVisibility(View.INVISIBLE);
                this.isLongPressDragEnabled = false;
                this.isItemViewSwipeEnabled = false;
                break;
            }
            case R.id.connect_ib: {
                if (getResources().getBoolean(R.bool.showPromptText)
                        && Utilities.getPromptTextSwitch(this)) {
                    View rootView = this.findViewById(android.R.id.content).getRootView();
                    new MaterialTapTargetPrompt.Builder(this)
                            .setTarget(v)
                            .setClipToView(rootView)
                            .setPrimaryText(this.getString(R.string.ID_PROMPT_CONNECT_DVR))
                            .setSecondaryText(this.getString(R.string.ID_PROMPT_CONNECT_DVR_DETAIL))
                            .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                @Override
                                @android.annotation.SuppressLint("NonConstantResourceId")
                                public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                    if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                        ManageDvrActivity.this.handleConnectDvrFunction();
                                    }
                                }
                            })
                            .show();
                }
                else {
                    ManageDvrActivity.this.handleConnectDvrFunction();
                }
                break;
            }
            // Phase 3: Site filter/management
            case R.id.site_filter_tv: {
                showSiteFilterDialog();
                break;
            }
            case R.id.site_manage_tv: {
                showSiteManageDialog();
                break;
            }
            case R.id.notif_settings_tv: {
                startActivity(new Intent(this, NotificationSettingsActivity.class));
                break;
            }
            case R.id.front_layout: {
                int row = (int) v.getTag(R.id.item_position_key);
                if (this.mSelectedRow != row) {
                    this.mSelectedRow = row;
                    final Cursor cursor = this.getContentResolver().query(
                            ((DVRApplication)this.getApplication()).getURI(),
                            null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
                    if (cursor != null) {
                        cursor.moveToPosition(this.mSelectedRow);
                        String userName = cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.NAME));
//                    this.dvr_name_tv.setText(userName);

//                        cursor.close();
                    }
                }
                else {
                    this.mSelectedRow = -1;
                }

                this.mDvrAdapter.setSelectedRow(this.mSelectedRow);
                break;
            }
            case R.id.control_ib: {
                int row = (int) v.getTag(R.id.item_position_key);

                final Cursor cursor = this.getContentResolver().query(
                        ((DVRApplication)this.getApplication()).getURI(),
                        null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
                if (cursor != null) {
                    cursor.moveToPosition(row);
                    Intent intent = new Intent(this, MyRemoteIRActivity.class);
                    intent.putExtra(DVRHosts.DVR.USER, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.USER)));
                    intent.putExtra(DVRHosts.DVR.HOST, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.HOST)));
                    intent.putExtra(DVRHosts.DVR.PASSWORD, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.PASSWORD)));
                    intent.putExtra(DVRHosts.DVR.PORT, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.PORT)));
//                    cursor.close();

                    this.startActivity(intent);
                }
                break;
            }
        }
    }

    private void handleAddDvrFunction() {
        Intent intent = new Intent(this, AddDvrActivity.class);
        Bundle bundle = new Bundle();
        bundle.putInt(Meta.DVRHOSTS_MODE_KEY, DVRHosts.ADD);
        int maxId = 0;
        final Cursor cursor = this.getContentResolver().query(
                ((DVRApplication) this.getApplication()).getMaxIdURI(),
                null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
        if (cursor != null) {
            if (cursor.moveToLast()) {
                maxId = cursor.getInt(0) + 1;
            }
//            cursor.close();
        }
        bundle.putString(DVRHosts.DVR.INSIDE_ID, String.valueOf(maxId));
        intent.putExtras(bundle);
        this.startActivityForResult(intent, Meta.GO_TO_ADD_DVR_ACTIVITY_REQUEST);
    }

    private void handleEditDvrFunction() {
        if (this.mSelectedRow < 0) {
            return;
        }
        Intent intent = new Intent(this, AddDvrActivity.class);
        Bundle bundle = new Bundle();

        final Cursor cursor = this.getContentResolver().query(
                ((DVRApplication) this.getApplication()).getURI(),
                null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
        if (cursor != null) {
            cursor.moveToPosition(this.mSelectedRow);
            bundle.putInt(Meta.DVRHOSTS_MODE_KEY, DVRHosts.UPDATE);
            bundle.putInt(DVRHosts.DVR._ID, cursor.getInt(cursor.getColumnIndexOrThrow(DVRHosts.DVR._ID)));
            bundle.putString(DVRHosts.DVR.INSIDE_ID, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.INSIDE_ID)));
            bundle.putString(DVRHosts.DVR.NAME, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.NAME)));
            bundle.putString(DVRHosts.DVR.HOST, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.HOST)));
            bundle.putString(DVRHosts.DVR.PORT, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.PORT)));
            bundle.putString(DVRHosts.DVR.USER, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.USER)));
            bundle.putString(DVRHosts.DVR.PASSWORD, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.PASSWORD)));
            intent.putExtras(bundle);
            this.startActivityForResult(intent, Meta.GO_TO_ADD_DVR_ACTIVITY_REQUEST);
//            cursor.close();
        }
    }

    private void handleArrangeDvrFunction() {
        if (!isEditing) {
            this.isEditing = true;
            this.mDvrAdapter.setLockDrag(true);
            this.arrange_ib.setImageDrawable(this.getDrawable(R.drawable.selector_manage_dvr_arrange_finish));
            this.arrange_tv.setText(this.getString(R.string.Ending_Sort));
            this.isLongPressDragEnabled = true;
        }
        else {
            this.isEditing = false;
            this.mDvrAdapter.setLockDrag(false);
            this.arrange_ib.setImageDrawable(this.getDrawable(R.drawable.selector_manage_dvr_arrange));
            this.arrange_tv.setText(this.getString(R.string.Sort_Device));
            this.isLongPressDragEnabled = false;
        }
    }

    private void handleConnectDvrFunction() {
        if (this.mSelectedRow < 0) {
            return;
        }

        final Cursor cursor = this.getContentResolver().query(
                ((DVRApplication) this.getApplication()).getURI(),
                null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
        if (cursor != null) {
            cursor.moveToPosition(this.mSelectedRow);
            int _id = cursor.getInt(cursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));

            Intent intent = new Intent();
            Bundle extras = new Bundle();

            extras.putString(DVRHosts.DVR._ID, Integer.toString(_id));
            extras.putString(DVRHosts.DVR.NAME, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.NAME)));
            extras.putString(DVRHosts.DVR.USER, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.USER)));
            extras.putString(DVRHosts.DVR.HOST, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.HOST)));
            extras.putString(DVRHosts.DVR.PASSWORD, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.PASSWORD)));
            extras.putString(DVRHosts.DVR.PORT, cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.PORT)));

            Log.d(TAG, "uuid= " + cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.UUID)));
            /*Andi109+ S Onvif*/
            String sMethod = cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.TYPE));
            if (null != sMethod && !sMethod.equals("")) {
                extras.putString(DVRHosts.DVR.TYPE, sMethod);
            } else {
                extras.putString(DVRHosts.DVR.TYPE, getResources().getString(R.string.connectDVR));
            }
            /*Andi109+ E Onvif*/
            intent.putExtras(extras);
//            cursor.close();

            this.setResult(RESULT_OK, intent);
            this.finish();
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        switch (buttonView.getId()) {
            case R.id.notify_switch: {
                int row = (int) buttonView.getTag(R.id.item_position_key);
                break;
            }
        }
    }

    // Phase 3: Site filter/management methods

    private void updateSiteFilterLabel() {
        if (this.site_filter_tv == null) return;
        if (this.mCurrentSiteFilter == SiteManager.ALL_SITES) {
            this.site_filter_tv.setText(getString(R.string.site_all));
        } else if (this.mCurrentSiteFilter == SiteManager.UNASSIGNED) {
            this.site_filter_tv.setText(getString(R.string.site_unassigned));
        } else {
            java.util.List<SiteManager.Site> sites = this.mSiteManager.getSites();
            for (SiteManager.Site s : sites) {
                if (s.id == this.mCurrentSiteFilter) {
                    this.site_filter_tv.setText(s.name);
                    return;
                }
            }
            this.site_filter_tv.setText(getString(R.string.site_all));
        }
    }

    private void applySiteFilter(int siteId) {
        this.mCurrentSiteFilter = siteId;
        this.mSiteManager.setLastSiteId(siteId);
        updateSiteFilterLabel();
        if (this.mDvrAdapter != null) {
            this.mDvrAdapter.setSiteFilter(siteId);
        }
    }

    private void showSiteFilterDialog() {
        java.util.List<SiteManager.Site> sites = this.mSiteManager.getSites();
        String[] items = new String[sites.size() + 2];
        items[0] = getString(R.string.site_all);
        items[1] = getString(R.string.site_unassigned);
        for (int i = 0; i < sites.size(); i++) {
            items[i + 2] = sites.get(i).name;
        }

        int checkedIndex = 0;
        if (mCurrentSiteFilter == SiteManager.UNASSIGNED) {
            checkedIndex = 1;
        } else {
            for (int i = 0; i < sites.size(); i++) {
                if (sites.get(i).id == mCurrentSiteFilter) {
                    checkedIndex = i + 2;
                    break;
                }
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.site_assign_title))
                .setSingleChoiceItems(items, checkedIndex, (dialog, which) -> {
                    int selectedSiteId;
                    if (which == 0) {
                        selectedSiteId = SiteManager.ALL_SITES;
                    } else if (which == 1) {
                        selectedSiteId = SiteManager.UNASSIGNED;
                    } else {
                        selectedSiteId = sites.get(which - 2).id;
                    }
                    applySiteFilter(selectedSiteId);
                    dialog.dismiss();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void showSiteManageDialog() {
        java.util.List<SiteManager.Site> sites = this.mSiteManager.getSites();
        String[] items = new String[sites.size() + 1];
        items[0] = "+ " + getString(R.string.site_add_title);
        for (int i = 0; i < sites.size(); i++) {
            items[i + 1] = sites.get(i).name;
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.site_manage_title))
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        showAddSiteDialog();
                    } else {
                        showSiteActionDialog(sites.get(which - 1));
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void showAddSiteDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(getString(R.string.site_name_hint));

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.site_add_title))
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, getString(R.string.site_name_empty), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    SiteManager.Site site = this.mSiteManager.addSite(name);
                    Toast.makeText(this, getString(R.string.site_added, name), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void showSiteActionDialog(SiteManager.Site site) {
        String[] actions = {
                getString(R.string.site_rename_title),
                getString(R.string.site_delete)
        };
        new AlertDialog.Builder(this)
                .setTitle(site.name)
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        showRenameSiteDialog(site);
                    } else {
                        new AlertDialog.Builder(this)
                                .setMessage(getString(R.string.site_delete_confirm, site.name))
                                .setPositiveButton(android.R.string.ok, (d2, w2) -> {
                                    this.mSiteManager.deleteSite(site.id);
                                    if (this.mCurrentSiteFilter == site.id) {
                                        applySiteFilter(SiteManager.ALL_SITES);
                                    }
                                    Toast.makeText(this, getString(R.string.site_deleted), Toast.LENGTH_SHORT).show();
                                })
                                .setNegativeButton(getString(R.string.cancel), null)
                                .show();
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void showRenameSiteDialog(SiteManager.Site site) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(site.name);
        input.setSelection(site.name.length());

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.site_rename_title))
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, getString(R.string.site_name_empty), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    this.mSiteManager.renameSite(site.id, name);
                    updateSiteFilterLabel();
                    Toast.makeText(this, getString(R.string.site_renamed), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    /**
     * Called from DvrAdapter on long-press to assign device to a site.
     */
    public void showAssignDeviceToSiteDialog(long dvrId, String dvrName) {
        java.util.List<SiteManager.Site> sites = this.mSiteManager.getSites();
        String[] items = new String[sites.size() + 1];
        items[0] = getString(R.string.site_unassigned);
        for (int i = 0; i < sites.size(); i++) {
            items[i + 1] = sites.get(i).name;
        }

        int currentSiteId = this.mSiteManager.getDeviceSiteId(dvrId);
        int checkedIndex = 0;
        for (int i = 0; i < sites.size(); i++) {
            if (sites.get(i).id == currentSiteId) {
                checkedIndex = i + 1;
                break;
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.site_assign_title) + " - " + dvrName)
                .setSingleChoiceItems(items, checkedIndex, (dialog, which) -> {
                    int siteId;
                    if (which == 0) {
                        siteId = SiteManager.UNASSIGNED;
                    } else {
                        siteId = sites.get(which - 1).id;
                    }
                    this.mSiteManager.assignDeviceToSite(dvrId, siteId);
                    if (this.mDvrAdapter != null) {
                        this.mDvrAdapter.notifyDataSetChanged();
                    }
                    dialog.dismiss();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }
}
