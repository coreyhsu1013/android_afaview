package com.icatchinc.dvr.Adapters;

import android.app.Activity;
import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.chauthai.swipereveallayout.SwipeRevealLayout;
import com.chauthai.swipereveallayout.ViewBinderHelper;
import com.icatchinc.dvr.Activities.ManageDvrActivity;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.SiteManager;
import com.icatchinc.dvr.Utilities;

import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.DVRHosts;

public class DvrAdapter extends BaseCursorAdapter<DvrAdapter.DvrViewHolder> implements ItemMoveSwipeListener {
    private Activity mActivity;
    private View.OnClickListener onClickListener;
    private CompoundButton.OnCheckedChangeListener onCheckedChangeListener;
    private int mSelectedRow = -1;
    private boolean isOnControlState = false;
    private boolean isOnSettingNotify = false;
    private final ViewBinderHelper binderHelper = new ViewBinderHelper();
    private boolean isLockDrag = false;

    // Phase 3: Site filtering
    private SiteManager mSiteManager;
    private int mSiteFilter = SiteManager.ALL_SITES;

    public void setSiteManager(SiteManager siteManager) {
        this.mSiteManager = siteManager;
    }

    public void setSiteFilter(int siteId) {
        this.mSiteFilter = siteId;
        this.notifyDataSetChanged();
    }

    public DvrAdapter(Cursor c, Activity mActivity, View.OnClickListener onClickListener, CompoundButton.OnCheckedChangeListener onCheckedChangeListener) {
        super(c);
        this.mActivity = mActivity;
        this.onClickListener = onClickListener;
        this.onCheckedChangeListener = onCheckedChangeListener;
    }

    @NonNull
    @Override
    public DvrAdapter.DvrViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_dvr, parent, false);
        DvrViewHolder viewHolder = new DvrViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(DvrViewHolder holder, Cursor cursor) {
//        holder.itemView.setTag(R.id.item_position_key, cursor.getPosition());
        holder.front_layout.setTag(R.id.item_position_key, cursor.getPosition());
//        holder.itemView.setOnClickListener(this.onClickListener);

        // Phase 3: Site-based visibility filtering
        if (mSiteManager != null && mSiteFilter != SiteManager.ALL_SITES) {
            long dvrId = cursor.getLong(cursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));
            int deviceSiteId = mSiteManager.getDeviceSiteId(dvrId);
            if (mSiteFilter == SiteManager.UNASSIGNED) {
                if (deviceSiteId != SiteManager.UNASSIGNED) {
                    holder.itemView.setVisibility(View.GONE);
                    holder.itemView.setLayoutParams(new RecyclerView.LayoutParams(0, 0));
                    return;
                }
            } else {
                if (deviceSiteId != mSiteFilter) {
                    holder.itemView.setVisibility(View.GONE);
                    holder.itemView.setLayoutParams(new RecyclerView.LayoutParams(0, 0));
                    return;
                }
            }
        }
        holder.itemView.setVisibility(View.VISIBLE);
        holder.itemView.setLayoutParams(new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String id = cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.INSIDE_ID));
        binderHelper.bind(holder.swipeLayout, id);
        holder.bind();

        holder.swipeLayout.setOnClickListener(this.onClickListener);
        holder.swipeLayout.setLockDrag(this.isLockDrag);
        holder.swipeLayout.close(true);
        if (this.isLockDrag) {
            holder.sort_ll.setVisibility(View.VISIBLE);
        }
        else {
            holder.sort_ll.setVisibility(View.GONE);
        }

        if (this.mSelectedRow == cursor.getPosition()) {
            holder.itemView.setBackgroundColor(this.mActivity.getResources().getColor(R.color.colorPrimary4, null));
        }
        else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
        }

        String userName = cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.NAME));

        // Phase 3: Show site name badge next to device name
        if (mSiteManager != null) {
            long dvrIdForSite = cursor.getLong(cursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));
            int siteId = mSiteManager.getDeviceSiteId(dvrIdForSite);
            if (siteId != SiteManager.UNASSIGNED) {
                java.util.List<SiteManager.Site> allSites = mSiteManager.getSites();
                for (SiteManager.Site s : allSites) {
                    if (s.id == siteId) {
                        holder.dvr_name_tv.setText(userName + "  [" + s.name + "]");
                        break;
                    }
                }
            } else {
                holder.dvr_name_tv.setText(userName);
            }

            // Long-press to assign device to site
            holder.front_layout.setOnLongClickListener(v -> {
                if (mActivity instanceof ManageDvrActivity) {
                    ((ManageDvrActivity) mActivity).showAssignDeviceToSiteDialog(dvrIdForSite, userName);
                }
                return true;
            });
        } else {
            holder.dvr_name_tv.setText(userName);
        }

        if (!this.isOnControlState) {
            holder.control_ib.setVisibility(View.INVISIBLE);
        }
        else {
            holder.control_ib.setTag(R.id.item_position_key, cursor.getPosition());
            holder.control_ib.setVisibility(View.VISIBLE);
            holder.control_ib.setOnClickListener(this.onClickListener);
        }

        if (!this.isOnSettingNotify) {
            holder.notify_switch.setVisibility(View.INVISIBLE);
        }
        else {
            holder.notify_switch.setTag(R.id.item_position_key, cursor.getPosition());
            holder.notify_switch.setVisibility(View.VISIBLE);
            holder.notify_switch.setOnCheckedChangeListener(this.onCheckedChangeListener);
        }
//        cursor.getInt(cursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));
//        cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.HOST));
//        cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.PORT));
//        cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.USER));
//        cursor.getString(cursor.getColumnIndex(DVRHosts.DVR.PASSWORD));
    }

    public void setSelectedRow(int mSelectedRow) {
        this.mSelectedRow = mSelectedRow;
        this.notifyDataSetChanged();
    }

    public void setOnControlState(boolean onControlState) {
        isOnControlState = onControlState;
        this.notifyDataSetChanged();
    }

    public void setOnSettingNotify(boolean onSettingNotify) {
        isOnSettingNotify = onSettingNotify;
        this.notifyDataSetChanged();
    }

    public void setLockDrag(boolean lockDrag) {
        this.isLockDrag = lockDrag;
        Uri uri = ((DVRApplication) this.mActivity.getApplication()).getURI();
        final Cursor cursor = this.mActivity.getContentResolver().query(
                uri, null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
        super.swapCursor(cursor);
    }

    @Override
    public void swapCursor(Cursor newCursor) {
        super.swapCursor(newCursor);
    }

    @Override
    public boolean onItemMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
        Uri uri = ((DVRApplication) this.mActivity.getApplication()).getURI();

        int fromPosition = viewHolder.getAdapterPosition();
        Cursor fromCursor = getItem(fromPosition);
        String insideOfIdOfFromCursor = fromCursor.getString(fromCursor.getColumnIndex(DVRHosts.DVR.INSIDE_ID));
        String nameOfFromCursor = fromCursor.getString(fromCursor.getColumnIndex(DVRHosts.DVR.NAME));
        String hostOfFromCursor = fromCursor.getString(fromCursor.getColumnIndex(DVRHosts.DVR.HOST));
        String portOfFromCursor = fromCursor.getString(fromCursor.getColumnIndex(DVRHosts.DVR.PORT));
        String userOfFromCursor = fromCursor.getString(fromCursor.getColumnIndex(DVRHosts.DVR.USER));
        String passwordOfFromCursor = fromCursor.getString(fromCursor.getColumnIndex(DVRHosts.DVR.PASSWORD));
        int fromCursorId = fromCursor.getInt(fromCursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));
        Uri fromCursorUri = ContentUris.withAppendedId(uri, fromCursorId);

        int toPosition = target.getAdapterPosition();
        Cursor toCursor = getItem(toPosition);
        String insideOfIdOfToCursor = toCursor.getString(toCursor.getColumnIndex(DVRHosts.DVR.INSIDE_ID));
        String nameOfToCursor = toCursor.getString(toCursor.getColumnIndex(DVRHosts.DVR.NAME));
        String hostOfToCursor = toCursor.getString(toCursor.getColumnIndex(DVRHosts.DVR.HOST));
        String portOfToCursor = toCursor.getString(toCursor.getColumnIndex(DVRHosts.DVR.PORT));
        String userOfToCursor = toCursor.getString(toCursor.getColumnIndex(DVRHosts.DVR.USER));
        String passwordOfToCursor = toCursor.getString(toCursor.getColumnIndex(DVRHosts.DVR.PASSWORD));
        int toCursorId = toCursor.getInt(toCursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));
        Uri toCursorUri = ContentUris.withAppendedId(uri, toCursorId);

        ContentValues valuesForFromCursor = new ContentValues();
        valuesForFromCursor.put(DVRHosts.DVR.INSIDE_ID, insideOfIdOfToCursor);
        valuesForFromCursor.put(DVRHosts.DVR.NAME, nameOfFromCursor);
        valuesForFromCursor.put(DVRHosts.DVR.HOST, hostOfFromCursor);
        valuesForFromCursor.put(DVRHosts.DVR.PORT, portOfFromCursor);
        valuesForFromCursor.put(DVRHosts.DVR.USER, userOfFromCursor);
        valuesForFromCursor.put(DVRHosts.DVR.PASSWORD, passwordOfFromCursor);
        this.mActivity.getContentResolver().update(fromCursorUri, valuesForFromCursor, null, null);

        ContentValues valuesForToCursor = new ContentValues();
        valuesForToCursor.put(DVRHosts.DVR.INSIDE_ID, insideOfIdOfFromCursor);
        valuesForToCursor.put(DVRHosts.DVR.NAME, nameOfToCursor);
        valuesForToCursor.put(DVRHosts.DVR.HOST, hostOfToCursor);
        valuesForToCursor.put(DVRHosts.DVR.PORT, portOfToCursor);
        valuesForToCursor.put(DVRHosts.DVR.USER, userOfToCursor);
        valuesForToCursor.put(DVRHosts.DVR.PASSWORD, passwordOfToCursor);
        this.mActivity.getContentResolver().update(toCursorUri, valuesForToCursor, null, null);

        final Cursor cursor = this.mActivity.getContentResolver().query(
                uri, null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
        this.mSelectedRow = -1;
        ((ManageDvrActivity) this.mActivity).clearSelectedStatus();
        super.swapCursor(cursor);
        return true;
    }

    @Override
    public void onItemSwipe(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
        Uri uri = ((DVRApplication) this.mActivity.getApplication()).getURI();
        int position = viewHolder.getAdapterPosition();
        Cursor theCursor = getItem(position);
        int theCursorId = theCursor.getInt(theCursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));
        Uri theCursorUri = ContentUris.withAppendedId(uri, theCursorId);
        this.mActivity.getContentResolver().delete(theCursorUri, null, null);

        if (Utilities.getDefaultConnectionInfo(this.mActivity) != null) {
            Bundle defaultConnectionInfo = Utilities.getDefaultConnectionInfo(this.mActivity);
            String defaultHost = defaultConnectionInfo.getString(DVRHosts.DVR.HOST);
            String defaultPort = defaultConnectionInfo.getString(DVRHosts.DVR.PORT);

            String host = theCursor.getString(3);
            String port = theCursor.getString(4);

            if (host != null && host.equals(defaultHost)
                    && port != null && port.equals(defaultPort)) {
                Utilities.deleteDefaultConnectionInfo(this.mActivity);
            }
        }

        final Cursor cursor = this.mActivity.getContentResolver().query(
                uri, null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
        this.mSelectedRow = -1;
        ((ManageDvrActivity) this.mActivity).clearSelectedStatus();
        super.swapCursor(cursor);
    }

    /**
     * Only if you need to restore open/close state when the orientation is changed.
     * Call this method in {@link android.app.Activity#onSaveInstanceState(Bundle)}
     */
    public void saveStates(Bundle outState) {
        binderHelper.saveStates(outState);
    }

    /**
     * Only if you need to restore open/close state when the orientation is changed.
     * Call this method in {@link android.app.Activity#onRestoreInstanceState(Bundle)}
     */
    public void restoreStates(Bundle inState) {
        binderHelper.restoreStates(inState);
    }

    class DvrViewHolder extends RecyclerView.ViewHolder {
        SwipeRevealLayout swipeLayout;
        View delete_layout;
        View front_layout;
        View itemView;
        TextView dvr_name_tv;
        Switch notify_switch;
        ImageButton control_ib;
        LinearLayout sort_ll;

        public DvrViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            this.swipeLayout = itemView.findViewById(R.id.item_dvr_rl);
            this.front_layout = itemView.findViewById(R.id.front_layout);
            this.delete_layout = itemView.findViewById(R.id.delete_layout);
            this.dvr_name_tv = itemView.findViewById(R.id.dvr_name_tv);
            this.notify_switch = itemView.findViewById(R.id.notify_switch);
            this.control_ib = itemView.findViewById(R.id.control_ib);
            this.sort_ll = itemView.findViewById(R.id.sort_ll);
        }

        public void bind() {
            this.delete_layout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Uri uri = ((DVRApplication) DvrAdapter.this.mActivity.getApplication()).getURI();
                    Cursor theCursor = getItem(getAdapterPosition());
                    int theCursorId = theCursor.getInt(theCursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));
                    Uri theCursorUri = ContentUris.withAppendedId(uri, theCursorId);
                    DvrAdapter.this.mActivity.getContentResolver().delete(theCursorUri, null, null);

                    final Cursor cursor = DvrAdapter.this.mActivity.getContentResolver().query(
                            uri, null, null, null, DVRHosts.DVR.INSIDE_ID + " DESC");
                    DvrAdapter.this.mSelectedRow = -1;
                    ((ManageDvrActivity) DvrAdapter.this.mActivity).clearSelectedStatus();
                    DvrAdapter.super.swapCursor(cursor);
                }
            });


            this.front_layout.setOnClickListener(DvrAdapter.this.onClickListener);
        }
    }
}
