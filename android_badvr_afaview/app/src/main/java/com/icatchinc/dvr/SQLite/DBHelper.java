package com.icatchinc.dvr.SQLite;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DBHelper extends SQLiteOpenHelper
{
    private static final String TAG = DBHelper.class.getSimpleName();
    private Context mContext;

    public DBHelper(Context context)
    {
        super(context, Constants.DB_NAME,null, Constants.DB_VERSION);
        this.mContext = context;
    }

    //TABLE CREATION
    @Override
    public void onCreate(SQLiteDatabase db)
    {
        try
        {
            if (Constants.DB_VERSION == '1') {
                db.execSQL(Constants.CREATE_TB_3_V1);
                db.execSQL(Constants.CREATE_TB_4_V1);
            }
//            if (Constants.DB_VERSION == '2')
//                db.execSQL(Constants.CREATE_TB_V2);
//            if (Constants.DB_VERSION == '3')
//            {
//                db.execSQL(Constants.CREATE_TB_V3);
//                db.execSQL(Constants.CREATE_TB_V3_SETTINGS);
//                db.execSQL(Constants.CREATE_TB_V3_DISCONNECT_SETTINGS);
//            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    //TABLE UPGRADE
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)
    {
        Log.e(TAG, "Old:" + oldVersion + " New:" + newVersion);
//        if (oldVersion < '2')
//        {
//            db.execSQL(Constants.alter_table_1);
//        }
//        if (oldVersion < '3')
//        {
//            db.execSQL(Constants.alter_table_2);
//            db.execSQL(Constants.CREATE_TB_V3_SETTINGS);
//            db.execSQL(Constants.CREATE_TB_V3_DISCONNECT_SETTINGS);
//        }
    }
}
