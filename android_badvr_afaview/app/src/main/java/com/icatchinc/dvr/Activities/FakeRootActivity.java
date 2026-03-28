package com.icatchinc.dvr.Activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class FakeRootActivity extends AppCompatActivity {
    
    @Override  
    protected void onCreate(Bundle savedInstanceState) {
        
        super.onCreate(savedInstanceState);  
        Intent intent = (Intent)getIntent().clone();  
        intent.setClass(FakeRootActivity.this, MainActivity.class);
        startActivity(intent);  
        finish();  
    }  
}
