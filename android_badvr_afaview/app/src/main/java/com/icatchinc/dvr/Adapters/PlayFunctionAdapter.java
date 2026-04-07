package com.icatchinc.dvr.Adapters;

import android.content.res.Configuration;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.Handlers.PlayFunctionHandler;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Utilities;

import remotedvr.swiftconnection.dvr.RemoteDVRActivity;

public class PlayFunctionAdapter extends RecyclerView.Adapter<PlayFunctionAdapter.PlayFunctionViewHolder> {
    MainActivity mActivity;
    PlayFunctionHandler mPlayFunctionHandler;
    private View.OnClickListener onClickListener;
    public int mTotalWidth = 0;
    public int mTotalHeight;

    public PlayFunctionAdapter(MainActivity mActivity, PlayFunctionHandler mPlayFunctionHandler, View.OnClickListener onClickListener, int totalHeight) {
        this.mActivity = mActivity;
        this.mPlayFunctionHandler = mPlayFunctionHandler;
        this.onClickListener = onClickListener;
        this.mTotalHeight = totalHeight;
    }

    @NonNull
    @Override
    public PlayFunctionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_playfunction, parent, false);
        PlayFunctionViewHolder viewHolder = new PlayFunctionViewHolder(view);
        if (Configuration.ORIENTATION_PORTRAIT != this.mActivity.getResources().getConfiguration().orientation) {
            this.mTotalWidth = Utilities.getSizeOfScreen(this.mActivity).getWidth();
        }
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull PlayFunctionViewHolder holder, int position) {
        String firstButtonName = "";
        String secondButtonName = "";
        String thirdButtonName = "";
        String fourthButtonName = "";
        String fifthButtonName = "";

        int firstImageId = -1;
        int secondImageId = -1;
        int thirdImageId = -1;
        int fourthImageId = -1;
        int fifthImageId = -1;

        switch (position) {
            case 0: {
                firstButtonName = this.mActivity.getString(R.string.Rewind);
                firstImageId = R.drawable.selector_playfunction_rewind;
                thirdButtonName = this.mActivity.getString(R.string.Forward);
                thirdImageId = R.drawable.selector_playfunction_forward;
                fourthButtonName = this.mActivity.getString(R.string.PlayingSpeed);
                fourthImageId = R.drawable.selector_playfunction_pllayspeed;
                fifthButtonName = this.mActivity.getString(R.string.Return);
                fifthImageId = R.drawable.selector_playfunction_return;

                if (!RemoteDVRActivity.isStreamPause) {
                    secondImageId = R.drawable.selector_playfunction_stop;
                    secondButtonName = this.mActivity.getString(R.string.Stop);
                }
                else {
                    secondImageId = R.drawable.selector_playfunction_play;
                    secondButtonName = this.mActivity.getString(R.string.Play);
                    //firstImageId = 0;
                    //thirdImageId = 0;
                    //fourthImageId = 0;
                }



                break;
            }
            case 1: {
                firstImageId = R.drawable.selector_playfunction_range;
                if (!this.mActivity.m_is_on_download) {
                    firstButtonName = this.mActivity.getString(R.string.Download_Video);

                    secondImageId = R.drawable.selector_playfunction_download_manage;
                    secondButtonName = this.mActivity.getString(R.string.Download_Manage);

                    if (!this.mActivity.m_is_soundon) {
                        thirdImageId = R.drawable.selector_playfunction_soundoff;
                    }
                    else {
                        thirdImageId = R.drawable.selector_playfunction_soundon;
                    }
                    thirdButtonName = this.mActivity.getString(R.string.sound_button);
                    fourthImageId = R.drawable.selector_playfunction_multi4screen;
                    fourthButtonName = this.mActivity.getString(R.string.multi_screen_button);
                }
                else {
                    firstButtonName = this.mActivity.getString(R.string.Cancel_Download);

                    secondImageId = R.drawable.selector_playfunction_download_start;
                    secondButtonName = this.mActivity.getString(R.string.Starting_Download);

                    thirdImageId = R.drawable.selector_playfunction_download_manage;
                    thirdButtonName = this.mActivity.getString(R.string.Download_Manage);

                    if (!this.mActivity.m_is_soundon) {
                        fourthImageId = R.drawable.selector_playfunction_soundoff;
                    }
                    else {
                        fourthImageId = R.drawable.selector_playfunction_soundon;
                    }
                    fourthButtonName = this.mActivity.getString(R.string.sound_button);
                }
                fifthImageId = R.drawable.selector_playfunction_return;
                fifthButtonName = this.mActivity.getString(R.string.Return);
                break;
            }
            case 2: {
                if (!this.mActivity.m_is_on_download) {
                    if (!this.mActivity.m_is_hq) {
                        firstImageId = R.drawable.selector_playfunction_lq;
                    }
                    else {
                        firstImageId = R.drawable.selector_playfunction_hq;
                    }
                    firstButtonName = this.mActivity.getString(R.string.quality_button);
                    secondImageId = -1;
                    secondButtonName = "";
                }
                else {
                    firstImageId = R.drawable.selector_playfunction_multi4screen;
                    firstButtonName = this.mActivity.getString(R.string.multi_screen_button);
                    if (!this.mActivity.m_is_hq) {
                        secondImageId = R.drawable.selector_playfunction_lq;
                    }
                    else {
                        secondImageId = R.drawable.selector_playfunction_hq;
                    }
                    secondButtonName = this.mActivity.getString(R.string.quality_button);
                }

                thirdImageId = -1;
                thirdButtonName = "";
                fourthImageId = -1;
                fourthButtonName = "";
                fifthImageId = R.drawable.selector_playfunction_return;
                fifthButtonName = this.mActivity.getString(R.string.Return);
                break;
            }

            default:
                break;
        }

        holder.playfunction1_tv.setText(firstButtonName);
        holder.playfunction2_tv.setText(secondButtonName);
        holder.playfunction3_tv.setText(thirdButtonName);
        holder.playfunction4_tv.setText(fourthButtonName);
        holder.playfunction5_tv.setText(fifthButtonName);
        // Phase 3.1 a11y: mirror label as contentDescription so TalkBack
        // announces the dynamically-set icon meaning.
        holder.playfunction1_ib.setContentDescription(firstButtonName);
        holder.playfunction2_ib.setContentDescription(secondButtonName);
        holder.playfunction3_ib.setContentDescription(thirdButtonName);
        holder.playfunction4_ib.setContentDescription(fourthButtonName);
        holder.playfunction5_ib.setContentDescription(fifthButtonName);
        holder.playfunction1_ib.setTag(position);
        holder.playfunction1_ib.setBackground(null);
        holder.playfunction2_ib.setTag(position);
        holder.playfunction2_ib.setBackground(null);
        holder.playfunction3_ib.setTag(position);
        holder.playfunction3_ib.setBackground(null);
        holder.playfunction4_ib.setTag(position);
        holder.playfunction4_ib.setBackground(null);
        holder.playfunction5_ib.setTag(position);
        holder.playfunction5_ib.setBackground(null);
        if (firstImageId > 0) {
            holder.playfunction1_ib.setImageDrawable(this.mActivity.getDrawable(firstImageId));
            holder.playfunction1_ib.setOnClickListener(this.onClickListener);
        }
        else {
            holder.playfunction1_ib.setImageDrawable(null);
            holder.playfunction1_ib.setOnClickListener(null);
        }
        if (secondImageId > 0) {
            holder.playfunction2_ib.setImageDrawable(this.mActivity.getDrawable(secondImageId));
            holder.playfunction2_ib.setOnClickListener(this.onClickListener);
        }
        else {
            holder.playfunction2_ib.setImageDrawable(null);
            holder.playfunction2_ib.setOnClickListener(null);
        }
        if (thirdImageId > 0) {
            holder.playfunction3_ib.setImageDrawable(this.mActivity.getDrawable(thirdImageId));
            holder.playfunction3_ib.setOnClickListener(this.onClickListener);
        }
        else {
            holder.playfunction3_ib.setImageDrawable(null);
            holder.playfunction3_ib.setOnClickListener(null);
        }
        if (fourthImageId > 0) {
            holder.playfunction4_ib.setImageDrawable(this.mActivity.getDrawable(fourthImageId));
            holder.playfunction4_ib.setOnClickListener(this.onClickListener);
        }
        else {
            holder.playfunction4_ib.setImageDrawable(null);
            holder.playfunction4_ib.setOnClickListener(null);
        }
        if (fifthImageId > 0) {
            holder.playfunction5_ib.setImageDrawable(this.mActivity.getDrawable(fifthImageId));
            holder.playfunction5_ib.setOnClickListener(this.onClickListener);
        }
        else {
            holder.playfunction5_ib.setImageDrawable(null);
            holder.playfunction5_ib.setOnClickListener(null);
        }

        float ratioHeight = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 150, this.mActivity.getResources().getDisplayMetrics());
        double spaceValue = this.mTotalHeight / (ratioHeight / 5);
        int space = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (int) spaceValue, this.mActivity.getResources().getDisplayMetrics());
        double offsetValue = this.mTotalHeight / (ratioHeight / 10);
        int offset = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (int) offsetValue, this.mActivity.getResources().getDisplayMetrics());


        holder.playfunction1_tv.measure(0, 0);
        int textSize = holder.playfunction1_tv.getMeasuredHeight();
        int textInterval = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (float) 2.5, this.mActivity.getResources().getDisplayMetrics());

        int iconHeight = (this.mTotalHeight - (2 * space + textInterval + textSize + 2 * offset));

        LinearLayout.LayoutParams layoutParams1 = (LinearLayout.LayoutParams) holder.playfunction1_ib.getLayoutParams();
        layoutParams1.height = iconHeight;
        layoutParams1.width = iconHeight;

        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) holder.playfunction2_ib.getLayoutParams();
        layoutParams2.height = iconHeight;
        layoutParams2.width = iconHeight;

        LinearLayout.LayoutParams layoutParams3 = (LinearLayout.LayoutParams) holder.playfunction3_ib.getLayoutParams();
        layoutParams3.height = iconHeight;
        layoutParams3.width = iconHeight;

        LinearLayout.LayoutParams layoutParams4 = (LinearLayout.LayoutParams) holder.playfunction4_ib.getLayoutParams();
        layoutParams4.height = iconHeight;
        layoutParams4.width = iconHeight;

        LinearLayout.LayoutParams layoutParams5 = (LinearLayout.LayoutParams) holder.playfunction5_ib.getLayoutParams();
        layoutParams5.height = iconHeight;
        layoutParams5.width = iconHeight;

//        if (Configuration.ORIENTATION_PORTRAIT == this.mActivity.getResources().getConfiguration().orientation) {

//        }
//        else {
//            int column = 5;
//            layoutParams1.width = (this.mTotalWidth - (2 * horizontalSpace * column + 2 * horizontalOffset * column)) / column;
//            layoutParams1.height = layoutParams1.width;
//        }
    }

    @Override
    public int getItemCount() {
        return PlayFunctionHandler.MAX_PLAY_FUNCTIONS_PAGE_NUMBER;
    }

    static class PlayFunctionViewHolder extends RecyclerView.ViewHolder {
        ImageButton playfunction1_ib;
        TextView playfunction1_tv;
        ImageButton playfunction2_ib;
        TextView playfunction2_tv;
        ImageButton playfunction3_ib;
        TextView playfunction3_tv;
        ImageButton playfunction4_ib;
        TextView playfunction4_tv;
        ImageButton playfunction5_ib;
        TextView playfunction5_tv;

        public PlayFunctionViewHolder(@NonNull View itemView) {
            super(itemView);
            this.playfunction1_ib = itemView.findViewById(R.id.playfunction1_ib);
            this.playfunction1_tv = itemView.findViewById(R.id.playfunction1_tv);
            this.playfunction2_ib = itemView.findViewById(R.id.playfunction2_ib);
            this.playfunction2_tv = itemView.findViewById(R.id.playfunction2_tv);
            this.playfunction3_ib = itemView.findViewById(R.id.playfunction3_ib);
            this.playfunction3_tv = itemView.findViewById(R.id.playfunction3_tv);
            this.playfunction4_ib = itemView.findViewById(R.id.playfunction4_ib);
            this.playfunction4_tv = itemView.findViewById(R.id.playfunction4_tv);
            this.playfunction5_ib = itemView.findViewById(R.id.playfunction5_ib);
            this.playfunction5_tv = itemView.findViewById(R.id.playfunction5_tv);
        }
    }
}
