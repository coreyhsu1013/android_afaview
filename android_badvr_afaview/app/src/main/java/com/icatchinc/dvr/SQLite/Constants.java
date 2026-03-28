package com.icatchinc.dvr.SQLite;

/**
 * Created by vigorcloud2 on 2017/12/14.
 */

public class Constants {
    //DB PROPERTIES
    public static final String DB_NAME = "badvr_DB";
    public static final int DB_VERSION = '1';

    //TABLE 1 NAME
    public static final String TB_NAME = "dvr_TB";

    //TABLE 1 COLUMNS
    public static final String ID = "id";
    public static final String PACKAGE_NAME = "packageName";
    public static final String SCHEDULE_TIME = "scheduleTime";
    public static final String REPEAT_TYPE = "repeatType";
    public static final String REQUEST_CODE = "requestCode";
    public static final String ACTION_TYPE = "actionType";

    //TABLE 1 STATEMENT
    public static final String CREATE_TB_V1 = "CREATE TABLE " + TB_NAME + "(" + ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            PACKAGE_NAME + " TEXT NOT NULL," +
            SCHEDULE_TIME + " DOUBLE," +
            REPEAT_TYPE + " TEXT NOT NULL," +
            REQUEST_CODE + " INTEGER," +
            ACTION_TYPE + " INTEGER);";


    //TABLE 2 NAME
    public static final String TB_2_NAME = "flow_record_TB";

    //TABLE 2 COLUMNS
    public static final String RECORD_TIME = "recordTime";
    public static final String FLOW_COUNT = "flowCount";

    //TABLE 2 STATEMENT
    public static final String CREATE_TB_2_V1 = "CREATE TABLE " + TB_2_NAME + "(" + ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            RECORD_TIME + " DOUBLE," +
            FLOW_COUNT + " TEXT NOT NULL);";

    //TABLE 3 NAME
    public static final String TB_3_NAME = "custom_ad_TB";

    //TABLE 3 COLUMNS
    public static final String AD_ID = "adId";
    public static final String LINK = "link";
    public static final String IMAGE_URL = "imageUrl";
    public static final String UPDATED_DATE = "uploadDate";

    //TABLE 3 STATEMENT
    public static final String CREATE_TB_3_V1 = "CREATE TABLE " + TB_3_NAME + "(" + ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            AD_ID + " TEXT NOT NULL," +
            LINK + " TEXT NOT NULL," +
            IMAGE_URL + " TEXT NOT NULL," +
            UPDATED_DATE + " TEXT NOT NULL);";

    //TABLE 4 NAME
    public static final String TB_4_NAME = "backup_file_TB";

    //TABLE 4 COLUMNS
    public static final String RECORD_DATE = "recordDate";
    public static final String FILE_NAME = "fileName";
    public static final String FILE_SIZE = "fileSize";
    public static final String CHANNEL = "channel";
    public static final String UPLOAD_DATE = "uploadDate";

    //TABLE 4 STATEMENT
    public static final String CREATE_TB_4_V1 = "CREATE TABLE " + TB_4_NAME + "(" + ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            RECORD_DATE + " TEXT NOT NULL," +
            FILE_NAME + " TEXT NOT NULL," +
            FILE_SIZE + " TEXT NOT NULL," +
            CHANNEL + " TEXT NOT NULL," +
            UPLOAD_DATE + " TEXT NOT NULL);";
}
