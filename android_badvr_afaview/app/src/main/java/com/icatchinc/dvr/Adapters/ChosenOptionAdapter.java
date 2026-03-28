package com.icatchinc.dvr.Adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.RecyclerView;

import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.SkuDetails;
import com.icatchinc.dvr.Dialogs.ChosenOptionDialog;
import com.icatchinc.dvr.MyApplication;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Services.Data.SubscriptionStatus;
import com.icatchinc.dvr.Services.Data.billing.BillingUtilities;
import com.icatchinc.dvr.Utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ChosenOptionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private FragmentActivity mActivity;
    private ChosenOptionDialog.ChosenType mChosenType;
    //public MutableLiveData<Map<String, SkuDetails>> mSkusWithSkuDetails;
    public MutableLiveData<Map<String, ProductDetails>> mProductsWithProductDetails;
    private View.OnClickListener onClickListener;
    private CompoundButton.OnCheckedChangeListener onCheckedChangeListener;
    private ArrayList<String> mChosenData;

    private int mSelectedRow = 0;

    public ChosenOptionAdapter(FragmentActivity mActivity, View.OnClickListener onClickListener, ArrayList<String> mChosenData, ChosenOptionDialog.ChosenType mChosenType) {
        this(mActivity, onClickListener, null, mChosenData, mChosenType);
    }

    public ChosenOptionAdapter(FragmentActivity mActivity, View.OnClickListener onClickListener, CompoundButton.OnCheckedChangeListener onCheckedChangeListener, ArrayList<String> mChosenData, ChosenOptionDialog.ChosenType mChosenType) {
        this(mActivity, onClickListener, onCheckedChangeListener, mChosenData, mChosenType, null);
    }

    public ChosenOptionAdapter(FragmentActivity mActivity, View.OnClickListener onClickListener, CompoundButton.OnCheckedChangeListener onCheckedChangeListener, ArrayList<String> mChosenData, ChosenOptionDialog.ChosenType mChosenType, MutableLiveData<Map<String, ProductDetails>> mProductsWithProductDetails) {
        this.mActivity = mActivity;
        this.onClickListener = onClickListener;
        this.onCheckedChangeListener = onCheckedChangeListener;
        this.mChosenData = mChosenData;
        this.mChosenType = mChosenType;
        //this.mSkusWithSkuDetails = mSkusWithSkuDetails;

        this.mProductsWithProductDetails = this.mProductsWithProductDetails;

        if (this.mProductsWithProductDetails != null) {
            this.mProductsWithProductDetails.observe(this.mActivity, new Observer<Map<String, ProductDetails>>() {
                @Override
                public void onChanged(Map<String, ProductDetails> stringSkuDetailsMap) {
                    ChosenOptionAdapter.this.notifyDataSetChanged();
                }
            });
        }
    }

    @Override
    public int getItemViewType(int position) {
        switch (this.mChosenType) {
            case Settings:
                if (position == getItemCount() - 1 && this.mActivity.getResources().getBoolean(R.bool.showPromptText)) {
                    return 0;
                }
                else if (position > 0
                        && this.mProductsWithProductDetails != null
                        && this.mProductsWithProductDetails.getValue() != null
                        && this.mProductsWithProductDetails.getValue().size() > 0) {
                    return 1;
                }
                break;
        }

        return 0;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        switch (viewType) {
            case 1: {
                View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_purchase, parent, false);
                PurchaseViewHolder viewHolder = new PurchaseViewHolder(view);
                return viewHolder;
            }

            default: {
                View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_choose_channel_sound_on, parent, false);
                ChosenOptionViewHolder viewHolder = new ChosenOptionViewHolder(view);
                return viewHolder;
            }
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        holder.itemView.setTag(R.id.item_position_key, position);
        holder.itemView.setOnClickListener(this.onClickListener);

        switch (this.mChosenType) {
            case Settings:
                if (position == getItemCount() - 1 && this.mActivity.getResources().getBoolean(R.bool.showPromptText)) {
                    ChosenOptionViewHolder chosenOptionViewHolder = (ChosenOptionViewHolder) holder;
                    chosenOptionViewHolder.option_title_tv.setText(this.mChosenData.get(this.mChosenData.size() - 1));
                    boolean isEnable = Utilities.getPromptTextSwitch(this.mActivity);
                    chosenOptionViewHolder.option_switch.setChecked(isEnable);
                    chosenOptionViewHolder.option_switch.setOnCheckedChangeListener(this.onCheckedChangeListener);
                    chosenOptionViewHolder.channel_option_tv.setVisibility(View.GONE);
                    chosenOptionViewHolder.option_title_tv.setVisibility(View.VISIBLE);
                    chosenOptionViewHolder.option_switch.setVisibility(View.VISIBLE);
                    return;
                }
                else if (position > 0
                        && this.mProductsWithProductDetails != null
                        && this.mProductsWithProductDetails.getValue() != null
                        && this.mProductsWithProductDetails.getValue().size() > 0) {
                    PurchaseViewHolder purchaseViewHolder = (PurchaseViewHolder) holder;
                    int skuDetailsSize = this.mProductsWithProductDetails.getValue().values().size();
                    SkuDetails skuDetails = this.mProductsWithProductDetails.getValue().values().toArray(new SkuDetails[skuDetailsSize])[position - 1];
                    purchaseViewHolder.product_name_tv.setText(String.format("%s %s", this.mActivity.getString(R.string.SUBSCRIPTION), skuDetails.getTitle().split(" ")[0]));
                    purchaseViewHolder.product_price_tv.setText(String.format("%s / %s", skuDetails.getPrice(), this.mActivity.getString(R.string.YEAR)));
                    purchaseViewHolder.product_description_tv.setText(skuDetails.getDescription());
                    if (this.mSelectedRow == position) {
                        purchaseViewHolder.itemView.setBackgroundColor(this.mActivity.getColor(R.color.selectedBackgroundOfSettingItem));
                    }
                    else {
                        purchaseViewHolder.itemView.setBackgroundColor(Color.TRANSPARENT);
                    }
                    return;
                }
                break;
        }

        ChosenOptionViewHolder chosenOptionViewHolder = (ChosenOptionViewHolder) holder;
        chosenOptionViewHolder.channel_option_tv.setVisibility(View.VISIBLE);
        chosenOptionViewHolder.option_title_tv.setVisibility(View.GONE);
        chosenOptionViewHolder.option_switch.setVisibility(View.GONE);
        if (this.mSelectedRow == position) {
            chosenOptionViewHolder.itemView.setBackgroundColor(this.mActivity.getColor(R.color.selectedBackgroundOfSettingItem));
        }
        else {
            chosenOptionViewHolder.itemView.setBackgroundColor(Color.TRANSPARENT);
        }

        if (this.mChosenData.size() > 0) {
            chosenOptionViewHolder.channel_option_tv.setText(this.mChosenData.get(position));
        }
        else {
            chosenOptionViewHolder.channel_option_tv.setText("");
        }
    }

    @Override
    public int getItemCount() {
        if (this.mProductsWithProductDetails == null
                || this.mProductsWithProductDetails.getValue() == null
                || this.mProductsWithProductDetails.getValue().size() == 0) {
            return this.mChosenData.size();
        }
        else {
            MyApplication application = (MyApplication) this.mActivity.getApplication();
            List<Purchase> purchases = application.getBillingClientLifecycle().purchases.getValue();
            List<SubscriptionStatus> subscriptions = application.getRepository().getSubscriptions().getValue();
            int skuSize = 0;
            for (int i = 0; i < this.mProductsWithProductDetails.getValue().size(); i++) {
                SkuDetails skuDetails = this.mProductsWithProductDetails.getValue().values().toArray(new SkuDetails[this.mProductsWithProductDetails.getValue().size()])[i];
                boolean isSkuOnServer = BillingUtilities
                        .serverHasSubscription(subscriptions, skuDetails.getSku());
                boolean isSkuOnDevice = BillingUtilities
                        .deviceHasGooglePlaySubscription(purchases, skuDetails.getSku());
                if (!isSkuOnServer && !isSkuOnDevice) {
                    skuSize += 1;
                }
            }

            return this.mChosenData.size() + skuSize;
        }
    }

    public int getSelectedRow() {
        return mSelectedRow;
    }

    public void setSelectedRow(int mSelectedRow) {
        this.mSelectedRow = mSelectedRow;
        this.notifyDataSetChanged();
    }

    class ChosenOptionViewHolder extends RecyclerView.ViewHolder {
        View itemView;
        TextView channel_option_tv;
        TextView option_title_tv;
        Switch option_switch;

        public ChosenOptionViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            this.channel_option_tv = itemView.findViewById(R.id.channel_option_tv);
            this.option_title_tv = itemView.findViewById(R.id.option_title_tv);
            this.option_switch = itemView.findViewById(R.id.option_switch);
        }
    }

    class PurchaseViewHolder extends RecyclerView.ViewHolder {
        TextView product_name_tv;
        TextView product_price_tv;
        TextView product_description_tv;

        public PurchaseViewHolder(@NonNull View itemView) {
            super(itemView);
            this.product_name_tv = itemView.findViewById(R.id.product_name_tv);
            this.product_price_tv = itemView.findViewById(R.id.product_price_tv);
            this.product_description_tv = itemView.findViewById(R.id.product_description_tv);
        }
    }
}
