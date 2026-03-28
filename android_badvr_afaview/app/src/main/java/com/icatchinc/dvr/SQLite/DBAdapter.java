package com.icatchinc.dvr.SQLite;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

public class DBAdapter {
    Context c;

    SQLiteDatabase db;
    DBHelper helper;

    public DBAdapter(Context c) {
        this.c = c;
        if (helper == null) {
            helper = new DBHelper(c);
        }
    }

    public DBAdapter openDB()
    {
        try
        {
            db = helper.getWritableDatabase();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return this;
    }

    public void closeDB(){
        try {
            helper.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public Cursor getBiggestId(String tableName) {
        if (db == null) {
            try
            {
                db = helper.getWritableDatabase();
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }
            return null;
        }

        try
        {
            String[] columns = {String.format("MAX(%s)", Constants.ID)};
            return db.query(tableName, columns, null, null,null,null,null);
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return null;
    }

    public Cursor getCountFromTable(String tableName) {
        if (db == null) {
            try
            {
                db = helper.getWritableDatabase();
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }
            return null;
        }

        try
        {
            String[] columns = {"COUNT(*)"};
            return db.query(tableName, columns, null, null,null,null,null);
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return null;
    }

    public Cursor getCustomAdData(String adId) {
        String[] columns = {Constants.ID,
                Constants.AD_ID,
                Constants.LINK,
                Constants.IMAGE_URL,
                Constants.UPDATED_DATE};

        StringBuilder selection = new StringBuilder();
        ArrayList<String> selectionArgs = new ArrayList<>();

        if (adId != null) {
            selection.append(String.format("%s = ?", Constants.AD_ID));
            selectionArgs.add(adId);
        }

        Cursor dbCursor = db.query(Constants.TB_3_NAME, columns,selection.toString(), selectionArgs.toArray(new String[0]),null,null,null);
        return dbCursor;
    }

    public long addCustomAd(String adId, String link, String imageUrl, String updateDate) {
        try{
            Cursor c = this.getCustomAdData(adId);
            if (!c.moveToNext()) {
                ContentValues cv = new ContentValues();
                cv.put(Constants.AD_ID, adId);
                cv.put(Constants.LINK, link);
                cv.put(Constants.IMAGE_URL, imageUrl);
                cv.put(Constants.UPDATED_DATE, updateDate);
                return db.insert(Constants.TB_3_NAME, Constants.ID, cv);
            }
            else {
                ContentValues cv = new ContentValues();
                cv.put(Constants.LINK, link);
                cv.put(Constants.IMAGE_URL, imageUrl);
                cv.put(Constants.UPDATED_DATE, updateDate);
                return db.update(Constants.TB_3_NAME, cv, Constants.AD_ID + " = ?", new String[] {adId});
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        return 0;
    }

    public int deleteCustomAdWithAdId(String adId) {
        if (db == null) {
            try
            {
                db = helper.getWritableDatabase();
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }
            return 0;
        }

        StringBuilder selection = new StringBuilder();
        ArrayList<String> selectionArgs = new ArrayList<>();

        if (adId != null) {
            selection.append(String.format("%s = ?", Constants.AD_ID));
            selectionArgs.add(adId);
        }

//        if (packageName != null) {
//            selection.append(String.format(" AND %s = ?", Constants.PACKAGE_NAME));
//            selectionArgs.add(packageName);
//        }

        try
        {
            return db.delete(Constants.TB_3_NAME, selection.toString(), selectionArgs.toArray(new String[0]));
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return 0;
    }

    public Cursor getBackupFileDataWithChannelAndUploadDate(String channel, String uploadDate) {
        String[] columns = {Constants.ID,
                Constants.RECORD_DATE,
                Constants.FILE_NAME,
                Constants.FILE_SIZE,
                Constants.CHANNEL,
                Constants.UPLOAD_DATE};

        StringBuilder selection = new StringBuilder();
        ArrayList<String> selectionArgs = new ArrayList<>();

        if (channel != null) {
            selection.append(String.format("%s = ?", Constants.CHANNEL));
            selectionArgs.add(channel);
        }

        if (uploadDate != null) {
            selection.append(String.format(" AND %s = ?", Constants.UPLOAD_DATE));
            selectionArgs.add(uploadDate);
        }

        Cursor dbCursor = db.query(Constants.TB_4_NAME, columns,selection.toString(), selectionArgs.toArray(new String[0]),null,null,null);
        return dbCursor;
    }

    public long addBackupFile(String recordDate, String fileName, String fileSize, String channel, String uploadDate) {
        try{
            Cursor c = this.getBackupFileDataWithChannelAndUploadDate(channel, uploadDate);
            if (!c.moveToNext()) {
                ContentValues cv = new ContentValues();
                cv.put(Constants.RECORD_DATE, recordDate);
                cv.put(Constants.FILE_NAME, fileName);
                cv.put(Constants.FILE_SIZE, fileSize);
                cv.put(Constants.CHANNEL, channel);
                cv.put(Constants.UPLOAD_DATE, uploadDate);
                return db.insert(Constants.TB_4_NAME, Constants.ID, cv);
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        return 0;
    }

    public int deleteBackupFileWithChannelAndUploadDate(String channel, String uploadDate) {
        if (db == null) {
            try
            {
                db = helper.getWritableDatabase();
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }
            return 0;
        }

        StringBuilder selection = new StringBuilder();
        ArrayList<String> selectionArgs = new ArrayList<>();

        if (channel != null) {
            selection.append(String.format("%s = ?", Constants.CHANNEL));
            selectionArgs.add(channel);
        }

        if (uploadDate != null) {
            selection.append(String.format(" AND %s = ?", Constants.UPLOAD_DATE));
            selectionArgs.add(uploadDate);
        }

        try
        {
            return db.delete(Constants.TB_4_NAME, selection.toString(), selectionArgs.toArray(new String[0]));
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return 0;
    }

    public byte[] getBitmapAsByteArray(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 0, outputStream);
        return outputStream.toByteArray();
    }
}
