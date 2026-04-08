package com.icatchinc.dvr;

import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.icatchinc.dvr.Services.Data.AppExecutors;
import com.icatchinc.dvr.Services.Data.Constants;
import com.icatchinc.dvr.Services.Data.DataRepository;
import com.icatchinc.dvr.Services.Data.billing.BillingClientLifecycle;
import com.icatchinc.dvr.Services.Data.disk.AppDatabase;
import com.icatchinc.dvr.Services.Data.disk.LocalDataSource;
import com.icatchinc.dvr.Services.Data.network.WebDataSource;
import com.icatchinc.dvr.Services.Data.network.firebase.FakeServerFunctions;
import com.icatchinc.dvr.Services.Data.network.firebase.ServerFunctions;
import com.icatchinc.dvr.Services.Data.network.firebase.ServerFunctionsImpl;

import remotedvr.swiftconnection.dvr.DVRApplication;

public class MyApplication extends DVRApplication implements LifecycleEventObserver {


    public static MyApplication singleton;

    public static MyApplication getInstance(){
        return singleton;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
        singleton = this;
        Foreground.init(this);
        // Email-pipeline: anonymous Firebase sign-in so DeviceSyncService
        // has a uid to write under, then mirror local devices + FCM token.
        try {
            com.icatchinc.dvr.sync.AuthBootstrap.ensureSignedIn(this);
        } catch (Throwable t) {
            Log.e("MyApplication", "[auth bootstrap] " + t);
        }
    }

    @Override
    public void onStateChanged(@NonNull LifecycleOwner source, @NonNull Lifecycle.Event event) {
        switch (event) {
            case ON_CREATE:
                Log.e("", "");
                break;

            case ON_START:
                Log.e("", "");
                break;

            case ON_RESUME: // App in foreground
                Log.e("", "");
                sendBroadcast(new Intent(Meta.HANDLE_APP_ON_FOREGROUND));
                break;

            case ON_PAUSE:
                Log.e("", "");
                break;

            case ON_STOP: //App in background
                Log.e("", "");
                sendBroadcast(new Intent(Meta.HANDLE_APP_ON_BACKGROUND));
                break;

            case ON_DESTROY:
                Log.e("", "");
                break;

            case ON_ANY:
                Log.e("", "");
                break;
        }
    }

    private final AppExecutors executors = new AppExecutors();

    public AppDatabase getDatabase() {
        return AppDatabase.getInstance(this);
    }

    public LocalDataSource getLocalDataSource() {
        return LocalDataSource.getInstance(executors, getDatabase());
    }

    public ServerFunctions getServerFunctions() {
        if (Constants.USE_FAKE_SERVER) {
            return FakeServerFunctions.getInstance();
        } else {
            return ServerFunctionsImpl.getInstance();
        }
    }

    public WebDataSource getWebDataSource() {
        return WebDataSource.getInstance(executors, getServerFunctions());
    }

    public BillingClientLifecycle getBillingClientLifecycle() {
        return BillingClientLifecycle.getInstance(this);
    }

    public DataRepository getRepository() {
        return DataRepository
                .getInstance(getLocalDataSource(), getWebDataSource(), getBillingClientLifecycle());
    }
}
