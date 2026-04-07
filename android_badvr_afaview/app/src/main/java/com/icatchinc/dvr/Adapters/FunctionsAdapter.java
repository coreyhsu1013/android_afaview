package com.icatchinc.dvr.Adapters;

import com.icatchinc.dvr.BuildConfig;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Utilities;
import com.icatchinc.dvr.widget.PowerfulImageButton;

import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.RemoteDVRActivity;

public class FunctionsAdapter extends RecyclerView.Adapter<FunctionsAdapter.FunctionsViewHolder> {
    private RemoteDVRActivity mActivity;
    private View.OnClickListener onClickListener;
    private View.OnTouchListener onTouchListener;
    private int mTotalWidth = 0;
    private int mTotalHeight = 0;
    private final boolean mIsSeniorMode;

    public FunctionsAdapter(RemoteDVRActivity mActivity, View.OnClickListener onClickListener, View.OnTouchListener onTouchListener, int totalHeight) {
        this.mActivity = mActivity;
        this.onClickListener = onClickListener;
        this.onTouchListener = onTouchListener;
        this.mTotalHeight = totalHeight;
        this.mIsSeniorMode = "senior".equals(
                mActivity.getSharedPreferences("ui_mode_prefs", Context.MODE_PRIVATE)
                        .getString("ui_mode", "normal"));
    }

    public void setTotalHeight(int mTotalHeight) {
        this.mTotalHeight = mTotalHeight;
        this.notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FunctionsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_function, parent, false);
        FunctionsViewHolder viewHolder = new FunctionsViewHolder(view);
//        if (Configuration.ORIENTATION_PORTRAIT != this.mActivity.getResources().getConfiguration().orientation) {
        this.mTotalWidth = Utilities.getSizeOfScreen(this.mActivity).getWidth();
//        }
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull FunctionsViewHolder holder, int position) {
        Object drawableId = Utilities.getInfosWithFunction(this.mActivity, position).get(0);
        if (drawableId != null) {
            holder.function_ib.setImageDrawable(this.mActivity.getDrawable((int) drawableId));
            holder.function_ib.setBackground(null);
            holder.function_tv.setVisibility(View.INVISIBLE);
            holder.function_ib.setVisibility(View.VISIBLE);
        }
        else {
            if (position == 7
                    && this.mActivity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
//                if (!RemoteDVRActivity.isPlayingMode) {
                    holder.function_tv.setVisibility(View.INVISIBLE);
                    holder.function_ib.setVisibility(View.VISIBLE);
//                }
//                else {
//                    holder.function_tv.setText(RemoteDVRActivity.mPlaySpeedInString);
//                    holder.function_tv.setVisibility(View.VISIBLE);
//                    holder.function_ib.setVisibility(View.INVISIBLE);
//                }
            }
            else if (position == 9
                    && this.mActivity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
                holder.function_tv.setVisibility(View.INVISIBLE);
                holder.function_ib.setVisibility(View.INVISIBLE);
            }
            else {
                holder.function_tv.setVisibility(View.INVISIBLE);
                holder.function_ib.setVisibility(View.INVISIBLE);
            }
        }
        // Phase 3.1 a11y: announce each function button by position.
        holder.function_ib.setContentDescription(getContentDescriptionForPosition(position));
        holder.function_ib.setTag(R.id.item_position_key, position);
        holder.function_ib.setOnClickListener(this.onClickListener);
        holder.function_ib.setOnTouchListener(this.onTouchListener);
        holder.function_ib.setEnabled(true);
        DVRApplication app = (DVRApplication) this.mActivity.getApplication();
        switch (position) {
            case 0:
                break;
            case 1:
                if (app.m_bConnected) {
                    if (app.getPeer().getRelays() != null && app.getPeer().getRelays().length > 0) {
                        holder.function_ib.setEnabled(true);
                    } else {
                        holder.function_ib.setEnabled(false);
                    }
                }
                else {
                    holder.function_ib.setEnabled(false);
                }
                break;
            case 2:
                if (app.m_bConnected) {
                    if (this.mActivity.m_ptzEnabled) {
                        holder.function_ib.setEnabled(true);
                    } else {
                        holder.function_ib.setEnabled(false);
                    }
                }
                else {
                    holder.function_ib.setEnabled(false);
                }
                break;
            case 3:
                break;
            case 4:
                break;
            case 5:
                break;
            case 6:
                break;
            case 7:
                break;
            case 8:
                break;
            case 9:
                break;
        }

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.function_ib.getLayoutParams();

        float ratioHeight = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 150, this.mActivity.getResources().getDisplayMetrics());
        double spaceValue = this.mTotalHeight / (ratioHeight / 1);
        int space = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (int) spaceValue, this.mActivity.getResources().getDisplayMetrics());
        double offsetValue = this.mTotalHeight / (ratioHeight / 7);
        int offset = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (int) offsetValue, this.mActivity.getResources().getDisplayMetrics());

        double horizontalSpaceValue = this.mTotalWidth / (1920.0 / 3);
        int horizontalSpace = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (int) horizontalSpaceValue, this.mActivity.getResources().getDisplayMetrics());
        double horizontalOffsetValue = this.mTotalWidth / (1920.0 / 10);
        int horizontalOffset = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (int) horizontalOffsetValue, this.mActivity.getResources().getDisplayMetrics());

        int row;
        int column;

        holder.function_name_tv.setTextColor(Color.WHITE);
        holder.function_name_tv.setText(Utilities.getNameWithFunction(this.mActivity, position));
        holder.function_name_tv.setVisibility(View.VISIBLE);

        // Phase 3: Scale text for senior mode
        if (mIsSeniorMode) {
            holder.function_name_tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        }

        holder.function_name_tv.measure(0, 0);
        int textSize = holder.function_name_tv.getMeasuredHeight();
        int textInterval = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2, this.mActivity.getResources().getDisplayMetrics());

//            params.bottomMargin = 0;
        if (Configuration.ORIENTATION_PORTRAIT == this.mActivity.getResources().getConfiguration().orientation) {
            row = 2;
            column = 5;
            int width = (this.mTotalHeight - (4 * space + 2 * textInterval + 2 * textSize + 4 * offset)) / 2;
            if (width * 5 + space * 10 + offset * 10 <= this.mTotalWidth)
            {
                params.height = width;
                params.width = width;
            }
            else
            {
                width = (this.mTotalWidth - (space * 10 + offset * 10)) / 5;
                params.height = width;
                params.width = width;
            }
        }
        else {
            row = 1;
            column = 10;
            params.width = (this.mTotalWidth - (2 * horizontalSpace * column + 2 * horizontalOffset * column)) / column;
            params.height = params.width;
        }
    }

    private String getContentDescriptionForPosition(int position) {
        switch (position) {
            case 0: return mActivity.getString(R.string.connect_button);
            case 1: return mActivity.getString(R.string.relay_button);
            case 2: return mActivity.getString(R.string.ptz_button);
            case 3: return mActivity.getString(R.string.sound_button);
            case 4: return mActivity.getString(R.string.multi_screen_button);
            case 5: return BuildConfig.FLAVOR.equals("afa")
                    ? mActivity.getString(R.string.voice_search)
                    : mActivity.getString(R.string.quality_button);
            case 6: return mActivity.getString(R.string.playback_button);
            case 7: return BuildConfig.FLAVOR.equals("afa")
                    ? mActivity.getString(R.string.voice_button)
                    : mActivity.getString(R.string.notification_button);
            case 8: return BuildConfig.FLAVOR.equals("afa")
                    ? mActivity.getString(R.string.Download_Video)
                    : mActivity.getString(R.string.voice_button);
            case 9: return mActivity.getString(R.string.system_button);
            default: return null;
        }
    }

    @Override
    public int getItemCount() {
        if (Configuration.ORIENTATION_LANDSCAPE == this.mActivity.getResources().getConfiguration().orientation) {
            return 10;
        }
        else {
            return 10;
        }
    }

    class FunctionsViewHolder extends RecyclerView.ViewHolder {
        LinearLayout function_ib_ll;
        PowerfulImageButton function_ib;
        TextView function_tv;
        TextView function_name_tv;

        public FunctionsViewHolder(@NonNull View itemView) {
            super(itemView);
            itemView.setOnClickListener(onClickListener);
            this.function_ib_ll = itemView.findViewById(R.id.function_ib_ll);
            this.function_ib = itemView.findViewById(R.id.function_ib);
            this.function_tv = itemView.findViewById(R.id.function_tv);
            this.function_name_tv = itemView.findViewById(R.id.function_name_tv);
        }
    }

}
