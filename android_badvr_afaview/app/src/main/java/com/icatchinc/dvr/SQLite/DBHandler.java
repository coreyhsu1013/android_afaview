package com.icatchinc.dvr.SQLite;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.icatchinc.dvr.Beans.BackupFile;
import com.icatchinc.dvr.Beans.CustomAd;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectInputStream;
import java.io.ObjectOutput;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Created by vigorcloud2 on 2017/12/21.
 */

public class DBHandler {

    private static DBHandler mDBHandler;
    final ReentrantLock mLock = new ReentrantLock();

    public static DBHandler Instance() {
        if (mDBHandler == null) {
            mDBHandler = new DBHandler();
        }
        return mDBHandler;
    }

    public int getBiggestId(Context mContext, String tableName) {
        mLock.lock();

        int biggestId = 0;
        DBAdapter dBadapter = new DBAdapter(mContext);
        dBadapter.openDB();
        Cursor c = dBadapter.getBiggestId(tableName);
        if (c == null) {
            return 0;
        }

        if (c.moveToFirst()) {
            biggestId = c.getInt(0);
        }

        if (this.getCountFromTable(mContext, tableName) > 0) {
            biggestId = Math.max(biggestId, 1);
        }

//        c.close();
        dBadapter.closeDB();

        mLock.unlock();
        return biggestId;
    }

    public int getCountFromTable(Context mContext, String tableName) {
//        mLock.lock();

        int count = 0;
        DBAdapter dBadapter = new DBAdapter(mContext);
        dBadapter.openDB();
        Cursor c = dBadapter.getCountFromTable(tableName);
        if (c == null) {
            return 0;
        }

        if (c.moveToFirst()) {
            count = c.getInt(0);
        }
//        c.close();
        dBadapter.closeDB();

//        mLock.unlock();
        return count;
    }

    public List<CustomAd> getCustomAds(Context mContext) {
        mLock.lock();

        List<CustomAd> customAdList = new ArrayList<>();
        DBAdapter dBadapter = new DBAdapter(mContext);

        dBadapter.openDB();
        Cursor c = dBadapter.getCustomAdData(null);

        while (c.moveToNext())
        {
//            HashMap<String, Object> hashMap = new HashMap<>();
//            hashMap.put(Constants.AD_ID, c.getString(1));
//            hashMap.put(Constants.LINK, c.getString(2));
//            hashMap.put(Constants.IMAGE_URL, c.getString(3));
//            hashMap.put(Constants.UPDATED_DATE, c.getString(4));
            CustomAd theCustomAd = new CustomAd(c.getString(1), c.getString(3), c.getString(2), c.getString(4));
//            if (c.getBlob(5).length > 0) {
//                hashMap.put(Constants.IMAGE, this.getImageByBytes(c.getBlob(5)));
//            }
//            else {
//                hashMap.put(Constants.IMAGE, null);
//            }

            customAdList.add(theCustomAd);
        }
        dBadapter.closeDB();

        mLock.unlock();
        return customAdList;
    }

    public void addCustomAd(Context mContext, String adId, String link, String imageUrl, String updateDate) {
        mLock.lock();

        DBAdapter dBadapter = new DBAdapter(mContext);
        dBadapter.openDB();
        dBadapter.addCustomAd(adId, link, imageUrl, updateDate);
        dBadapter.closeDB();

        mLock.unlock();
    }

//    public void updateImage(Context mContext, String adId, Bitmap image) {
//        DBAdapter dBadapter = new DBAdapter(mContext);
//        dBadapter.openDB();
//        dBadapter.updateImage(adId, image);
//        dBadapter.closeDB();
//    }

    public void deleteCustomAd(Context mContext, String adId) {
        mLock.lock();

        DBAdapter dBadapter = new DBAdapter(mContext);
        dBadapter.openDB();
        dBadapter.deleteCustomAdWithAdId(adId);
        dBadapter.closeDB();

        mLock.unlock();
    }

    public List<BackupFile> getBackupFiles(Context mContext, String channel, String uploadDate) {
        mLock.lock();

        List<BackupFile> backupFileList = new ArrayList<>();
        DBAdapter dBadapter = new DBAdapter(mContext);

        dBadapter.openDB();
        Cursor c = dBadapter.getBackupFileDataWithChannelAndUploadDate(channel, uploadDate);

        while (c.moveToNext())
        {
            BackupFile theBackupFile = new BackupFile(c.getString(1), c.getString(2), c.getString(3), c.getString(4), c.getString(5));
            backupFileList.add(theBackupFile);
        }
        dBadapter.closeDB();

        mLock.unlock();
        return backupFileList;
    }

    public void addBackupFile(Context mContext, String recordDate, String fileName, String fileSize, String channel, String uploadDate) {
        mLock.lock();

        DBAdapter dBadapter = new DBAdapter(mContext);
        dBadapter.openDB();
        dBadapter.addBackupFile(recordDate, fileName, fileSize, channel, uploadDate);
        dBadapter.closeDB();

        mLock.unlock();
    }

    public void deleteBackupFile(Context mContext, String channel, String uploadDate) {
        mLock.lock();

        DBAdapter dBadapter = new DBAdapter(mContext);
        dBadapter.openDB();
        dBadapter.deleteBackupFileWithChannelAndUploadDate(channel, uploadDate);
        dBadapter.closeDB();

        mLock.unlock();
    }

    public List<CustomAd> convertByteArrayToSerializableObject(byte[] data) {
        ByteArrayInputStream bis = new ByteArrayInputStream(data);
        try {
            ObjectInput in;
            in = new ObjectInputStream(bis);
            List<CustomAd> schedules = (List<CustomAd>) in.readObject();
            return schedules;
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        // ignore close exception

        return new ArrayList<>();
    }

    public byte[] convertSerializableObjectToByteArray(List<? extends Serializable> list) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            ObjectOutput out;
            out = new ObjectOutputStream(bos);
            out.writeObject(list);
            out.flush();
            return bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                bos.close();
            } catch (IOException ex) {
                // ignore close exception
            }
        }
        // ignore close exception

        return new byte[]{};
    }

    // convert from byte array to bitmap
    public Bitmap getImageByBytes(byte[] image) {
        return BitmapFactory.decodeByteArray(image, 0, image.length);
    }
}
