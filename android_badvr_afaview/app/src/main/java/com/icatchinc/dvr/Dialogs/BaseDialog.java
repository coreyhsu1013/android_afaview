package com.icatchinc.dvr.Dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import java.util.Objects;

public abstract class BaseDialog extends Dialog implements View.OnClickListener {
    FragmentActivity mActivity;
    private int mLayoutId;

    protected abstract void onCreateForDialog(Bundle savedInstanceState);
    public abstract void onClickForDialog(View view);
    public abstract void showForDialog();

    public BaseDialog(@NonNull FragmentActivity context, int layoutId) {
        super(context);
        this.mActivity = context;
        this.mLayoutId = layoutId;
    }

    @Override
    final protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.setContentView(this.mLayoutId);
        this.onCreateForDialog(savedInstanceState);
        Objects.requireNonNull(this.getWindow()).setBackgroundDrawableResource(android.R.color.transparent);
    }

    @Override
    final public void show() {
        this.showForDialog();
        super.show();
    }

    @Override
    final public void onClick(View view) {
        this.onClickForDialog(view);
    }
}
