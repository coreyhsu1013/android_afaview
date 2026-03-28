package com.icatchinc.dvr.Adapters;

import android.app.Activity;
import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class SpacesItemDecoration extends RecyclerView.ItemDecoration {
    private Activity mActivity;
    private int totalHeight;
    private int row;
    private int column;

    public SpacesItemDecoration(Activity mActivity, int totalHeight, int row, int column) {
        this.mActivity = mActivity;
        this.row = row;
        this.column = column;
        this.totalHeight = totalHeight;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view,
                               RecyclerView parent, RecyclerView.State state) {
        int Vertical_Margin = (this.totalHeight - parent.getChildAt(0).getHeight() * this.row) / (this.row + 1);

        //直屏
        if (this.row == 2) {
            outRect.left = 0;
            outRect.right = 0;

            //第一列Button
            if (parent.getChildLayoutPosition(view) < this.column) {
                outRect.top = 0;
                outRect.bottom = 0;
            }
            //第二列Button
            else {
                outRect.top = Vertical_Margin - 5;
                outRect.bottom = 0;
            }
        }
        //橫屏
        else if (this.row == 1) {
            outRect.left = 0;
            outRect.right = 0;
            outRect.top = 0;
            outRect.bottom = 0;
        }
    }
}
