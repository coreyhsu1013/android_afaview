package com.icatchinc.dvr.Adapters;

import android.app.Activity;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Utilities;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import remotedvr.swiftconnection.dvr.BackupFilesActivity;

import static com.icatchinc.dvr.Activities.DownloadManageActivity.FILE_CONTENT_URI;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {
    public final static String FILE_ID        = "file_id";
    public final static String FILE_SRC       = "file_src";
    public final static String FILE_THUMBNAIL = "file_thumbnail";

    Activity mActivity;
    private View.OnClickListener onClickListener;
    public ArrayList<HashMap<String, Object>> mList;
    private HashSet<Integer> mSelectedItems;
    private BackupFilesActivity.ImageLoader mImageLoader;
    private int mTotalWidth;
    private boolean m_is_editing = false;

    public MediaAdapter(Activity mActivity, View.OnClickListener onClickListener, ArrayList<HashMap<String, Object>> mList, BackupFilesActivity.ImageLoader mImageLoader, HashSet<Integer> mSelectedItems) {
        this.mActivity = mActivity;
        this.onClickListener = onClickListener;
        this.mList = mList;
        this.mImageLoader = mImageLoader;
        this.mSelectedItems = mSelectedItems;
        this.mTotalWidth = Utilities.getSizeOfScreen(this.mActivity).getWidth();
    }

    public void setIsEditing(boolean m_is_editing) {
        this.m_is_editing = m_is_editing;
        this.notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_media, parent, false);
        MediaViewHolder viewHolder = new MediaViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        HashMap<String, Object> item = this.mList.get(position);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            final BackupFilesActivity.FileHolder srcfile = (BackupFilesActivity.FileHolder) item.get(FILE_SRC);
            this.mImageLoader.load(holder.media_iv, srcfile);
        }
        else
        {
            Uri contentUri = (Uri) item.get(FILE_CONTENT_URI);
            try {
                Bitmap thumbnail =
                        this.mActivity.getContentResolver().loadThumbnail(
                                contentUri, new Size(640, 480), null);
                holder.media_iv.setImageBitmap(thumbnail);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        holder.media_iv.setTag(position);
        holder.media_iv.setOnClickListener(this.onClickListener);

        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) holder.media_iv.getLayoutParams();
        params.width = this.mTotalWidth / 3;
        params.height = params.width * 3 / 4;

        if (!this.m_is_editing) {
            holder.selected_iv.setVisibility(View.INVISIBLE);
        }
        else {
            if (this.mSelectedItems.contains(position)) {
                holder.selected_iv.setImageDrawable(this.mActivity.getDrawable(R.drawable.checkbox_on));
            }
            else {
                holder.selected_iv.setImageDrawable(this.mActivity.getDrawable(R.drawable.checkbox_off));
            }

            holder.selected_iv.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return this.mList.size();
    }

    static class MediaViewHolder extends RecyclerView.ViewHolder {
        ImageView media_iv;
        ImageView selected_iv;

        public MediaViewHolder(@NonNull View itemView) {
            super(itemView);
            this.media_iv = itemView.findViewById(R.id.media_iv);
            this.selected_iv = itemView.findViewById(R.id.selected_iv);
        }
    }
}
