package com.icatchinc.dvr.Dialogs;

import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import com.icatchinc.dvr.R;

import java.util.HashMap;

public class PromptDialog extends BaseDialog {
    public interface PromptDialogInterface {
        void onCreateForDialog(PromptDialog promptDialog, String identifier, Bundle savedInstanceState);
    }

    PromptDialogInterface promptDialogInterface = null;
    String mIdentifier = "";
    String mTitle = null;
    String mMessage = null;
    String mFirstButtonText = null;
    HashMap<String, View.OnClickListener> mOtherButtonMap = new HashMap<>();
    boolean isShowingNotShowAgain = false;
    View.OnClickListener mNotShowAgainClickListener = null;

    RelativeLayout top_rl;
    TextView title_tv;
    TextView message_tv;
    LinearLayout buttons_ll;
    TextView first_button_tv;
    RelativeLayout not_show_again_rl;
    LinearLayout not_show_again_ll;
    public ImageView check_iv;

    public PromptDialog(@NonNull FragmentActivity context, int layoutId, String title, String message) {
        this(context, layoutId, "", title, message, null, null, false, null);
    }

    public PromptDialog(@NonNull FragmentActivity context, int layoutId, String identifier, String title, String message, String firstButtonText, HashMap<String, View.OnClickListener> otherButtonMap, boolean isShowingNotShowAgain, View.OnClickListener mNotShowAgainClickListener) {
        super(context, layoutId);
        this.mIdentifier = identifier;
        if (title != null) {
            this.mTitle = title;
        }
        if (message != null) {
            this.mMessage = message;
        }
        if (firstButtonText != null) {
            this.mFirstButtonText = firstButtonText;
        }
        if (otherButtonMap != null && otherButtonMap.size() > 0) {
            this.mOtherButtonMap.putAll(otherButtonMap);
        }

        this.isShowingNotShowAgain = isShowingNotShowAgain;
    }

    public void setOtherButtonMap(HashMap<String, View.OnClickListener> otherButtonMap) {
        if (otherButtonMap != null && otherButtonMap.size() > 0) {
            this.mOtherButtonMap.putAll(otherButtonMap);
        }
    }

    public void setNotShowAgainClickListener(View.OnClickListener notShowAgainClickListener) {
        this.mNotShowAgainClickListener = notShowAgainClickListener;
    }

    public void setPromptDialogInterface(PromptDialogInterface promptDialogInterface) {
        this.promptDialogInterface = promptDialogInterface;
    }

    @Override
    protected void onCreateForDialog(Bundle savedInstanceState) {
        this.top_rl = this.findViewById(R.id.top_rl);
        this.title_tv = this.findViewById(R.id.title_tv);
        if (this.mTitle != null) {
            this.title_tv.setText(this.mTitle);
            this.title_tv.setVisibility(View.VISIBLE);
        }
        this.message_tv = this.findViewById(R.id.message_tv);
        if (this.mMessage != null) {
            this.message_tv.setText(this.mMessage);
            this.message_tv.setVisibility(View.VISIBLE);
        }
        this.buttons_ll = this.findViewById(R.id.buttons_ll);
        this.first_button_tv = this.findViewById(R.id.first_button_tv);
        if (this.mFirstButtonText != null) {
            this.first_button_tv.setText(this.mFirstButtonText);
        }
        this.first_button_tv.setOnClickListener(this);

        if (this.mOtherButtonMap.size() > 0) {
            for (String text : this.mOtherButtonMap.keySet()) {
                int viewWidth = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, this.mActivity.getResources().getDisplayMetrics());
                LinearLayout.LayoutParams layoutParams1 = new LinearLayout.LayoutParams(viewWidth, ViewGroup.LayoutParams.MATCH_PARENT);
                View view = new View(this.mActivity);
                view.setLayoutParams(layoutParams1);
                view.setBackgroundColor(Color.parseColor("#4DFFFFFF"));
                this.buttons_ll.addView(view);

                LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.first_button_tv.getLayoutParams();
                layoutParams2.weight = 1;
                layoutParams2.gravity = Gravity.CENTER;

                TextView theNewButton = new TextView(this.mActivity);
                theNewButton.setLayoutParams(layoutParams2);
                theNewButton.setTextColor(this.first_button_tv.getTextColors());

                float textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 5, this.mActivity.getResources().getDisplayMetrics());
                theNewButton.setTextSize(textSize);
                theNewButton.setText(text);
                theNewButton.setGravity(Gravity.CENTER);
                theNewButton.setOnClickListener(this.mOtherButtonMap.get(text));
                this.buttons_ll.addView(theNewButton);
            }
        }

        this.not_show_again_rl = this.findViewById(R.id.not_show_again_rl);
        this.not_show_again_ll = this.findViewById(R.id.not_show_again_ll);
        this.check_iv = this.findViewById(R.id.check_iv);

        if (this.isShowingNotShowAgain) {
            this.not_show_again_rl.setVisibility(View.VISIBLE);

            if (this.mNotShowAgainClickListener != null) {
                this.not_show_again_ll.setOnClickListener(this.mNotShowAgainClickListener);
            }
        }
        else {
            this.not_show_again_rl.setVisibility(View.GONE);
            this.not_show_again_ll.setOnClickListener(null);
        }

        if (this.promptDialogInterface != null) {
            this.promptDialogInterface.onCreateForDialog(this, this.mIdentifier, savedInstanceState);
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClickForDialog(View view) {
        switch (view.getId()) {
            case R.id.first_button_tv: {
                this.dismiss();
                break;
            }
        }
    }

    @Override
    public void showForDialog() {

    }
}
