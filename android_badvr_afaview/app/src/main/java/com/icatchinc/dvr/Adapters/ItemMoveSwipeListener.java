package com.icatchinc.dvr.Adapters;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public interface ItemMoveSwipeListener {
    /**
     * 設置1個監聽的interface
     *
     * onItemMove : 當item移動完的時候
     * onItemSwipe : 當item滑動完的時候
     */
    boolean onItemMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target);

    void onItemSwipe(@NonNull RecyclerView.ViewHolder viewHolder, int direction);
}
