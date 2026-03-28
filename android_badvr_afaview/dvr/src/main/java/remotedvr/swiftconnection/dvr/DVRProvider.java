package remotedvr.swiftconnection.dvr;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

import com.icatchinc.dvr.library.R;

import java.util.HashMap;


public class DVRProvider extends ContentProvider {

    private static final String TAG = "__DVRProvider__";

    private static final int    DVR_ID   = 0x10;
    private static final int    DVR_UUID = 0x11;
    private static final int    DVR_NONE = 0x12;
    private static final int    MAX_ID   = 0x13;

    // database name
    private static final String DATABASE_NAME = "dvr.db";
    private static final int DATABASE_VERSION = 8;

    // table name
    private static final String TABLE_NAME = "DVR";
    private static HashMap<String, String> sDVRHostMap;

    private UriMatcher sUriMatcher;
    private DatabaseHelper mOpenHelper;

    private static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS "
            + TABLE_NAME
            + " (" + DVRHosts.DVR._ID
            + " INTEGER PRIMARY KEY,"
            + DVRHosts.DVR.INSIDE_ID
            + " TEXT,"
            + DVRHosts.DVR.NAME
            + " TEXT,"
            + DVRHosts.DVR.HOST
            + " TEXT,"
            + DVRHosts.DVR.PORT
            + " TEXT,"
            + DVRHosts.DVR.USER
            + " TEXT,"
            + DVRHosts.DVR.PASSWORD
            + " TEXT,"
            + DVRHosts.DVR.TYPE
            + " TEXT,"
            + DVRHosts.DVR.CHANNEL
            + " INTEGER,"
            + DVRHosts.DVR.VERSION
            + " TEXT,"
            + DVRHosts.DVR.UUID
            + " TEXT"
            + "); ";

    //Uri.parse  
    public static final String DVR_PATH               = "dvr";
    public static final String DVR_PATH_UUID          = "dvr/uuid";
    public static final String CONTENT_TYPE           = "vnd.android.cursor.dir/dvr";
    public static final String CONTENT_TYPE_ITEM      = "vnd.android.cursor.item/dvr";
    public static final String CONTENT_TTPE_ITEM_UUID = "vnd.android.cursor.item/dvr/uuid";
    public static final String MAX_ID_PATH            = "max_id";
    protected           Uri    CONTENT_URI;
    protected           String AUTHORITY;

    @Override
    public boolean onCreate() {

        mOpenHelper = new DatabaseHelper(getContext());


        AUTHORITY = getContext().getResources().getString(R.string.providerAuthority);
        CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/" + DVR_PATH);

        sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
        sUriMatcher.addURI(AUTHORITY, DVR_PATH + "/#"     , DVR_ID);        // match: content://remotedvr.swiftconnection.DVRProvider/dvr/1
        // # -> number
        sUriMatcher.addURI(AUTHORITY, DVR_PATH_UUID + "/*", DVR_UUID);      // match: content://remotedvr.swiftconnection.DVRProvider/dvr/uuid/0000-0000-0000
        // * -> any token
        sUriMatcher.addURI(AUTHORITY, DVR_PATH, DVR_NONE);                  // match: content://remotedvr.swiftconnection.DVRProvider/dvr

        sUriMatcher.addURI(AUTHORITY, MAX_ID_PATH, MAX_ID);                  // match: content://remotedvr.swiftconnection.DVRProvider/dvr/max_id

        sDVRHostMap = new HashMap<>();
        sDVRHostMap.put(DVRHosts.DVR._ID, DVRHosts.DVR._ID);
        sDVRHostMap.put(DVRHosts.DVR.INSIDE_ID, DVRHosts.DVR.INSIDE_ID);
        sDVRHostMap.put(DVRHosts.DVR.NAME,     DVRHosts.DVR.NAME);
        sDVRHostMap.put(DVRHosts.DVR.HOST,     DVRHosts.DVR.HOST);
        sDVRHostMap.put(DVRHosts.DVR.PORT,     DVRHosts.DVR.PORT);
        sDVRHostMap.put(DVRHosts.DVR.USER,     DVRHosts.DVR.USER);
        sDVRHostMap.put(DVRHosts.DVR.PASSWORD, DVRHosts.DVR.PASSWORD);
        sDVRHostMap.put(DVRHosts.DVR.TYPE, DVRHosts.DVR.TYPE);
        sDVRHostMap.put(DVRHosts.DVR.CHANNEL,  DVRHosts.DVR.CHANNEL);
        sDVRHostMap.put(DVRHosts.DVR.UUID,     DVRHosts.DVR.UUID);
        sDVRHostMap.put(DVRHosts.DVR.VERSION,  DVRHosts.DVR.VERSION);

        return true;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {

        SQLiteDatabase db = mOpenHelper.getWritableDatabase();
        int count = 0;

        switch (sUriMatcher.match(uri)) {

            case DVR_ID:
                selection = DVRHosts.DVR._ID + "=?";
                selectionArgs = new String[]{uri.getPathSegments().get(1)};
                count = db.delete(TABLE_NAME, selection, selectionArgs);
                break;

            default:
                throw new IllegalArgumentException(TAG + "Unnown URI" + uri);
        }

        getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }

    @Override
    public String getType(Uri uri) {

        switch (sUriMatcher.match(uri)) {

            case DVR_ID:
                return CONTENT_TYPE_ITEM;

            case DVR_UUID:
                return CONTENT_TTPE_ITEM_UUID;

            case DVR_NONE:
                return CONTENT_TYPE;

            default:
                throw new IllegalArgumentException(TAG + "Uri IllegalArgument:" + uri);
        }
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {

        SQLiteDatabase db = mOpenHelper.getWritableDatabase();
        long rowId = db.insert(TABLE_NAME, DVRHosts.DVR.NAME, values);

        if (rowId > 0) {

            Uri _uri = ContentUris.withAppendedId(CONTENT_URI, rowId);
            getContext().getContentResolver().notifyChange(_uri, null);
            return _uri;
        }
        throw new SQLException("Failed to insert row into" + uri);
    }


    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs,
                        String sortOrder) {

        switch (sUriMatcher.match(uri)) {
            case DVR_NONE:
                projection = null;
                selection = null;
                selectionArgs = null;
                break;

            case DVR_ID:
                projection = null;
                selection = DVRHosts.DVR._ID + "=?";
                selectionArgs = new String[]{uri.getPathSegments().get(1)};
                break;

            case DVR_UUID:
                projection = null;
                selection = DVRHosts.DVR.UUID + "=?";
                selectionArgs = new String[]{uri.getLastPathSegment()};
                break;

            case MAX_ID:
                projection = new String[] {String.format("MAX(%s)", DVRHosts.DVR.INSIDE_ID)};
                selection = null;
                selectionArgs = null;
                break;

            default:
                throw new IllegalArgumentException(TAG + "Unknown URI " + uri);
        }

        SQLiteDatabase db = mOpenHelper.getReadableDatabase();
        Cursor c = db.query(TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder);
        c.setNotificationUri(getContext().getContentResolver(), uri);
        return c;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {

        SQLiteDatabase db = mOpenHelper.getWritableDatabase();
        int count = 0;

        switch (sUriMatcher.match(uri)) {

            case DVR_ID:
                selection = DVRHosts.DVR._ID + "=?";
                selectionArgs = new String[]{uri.getPathSegments().get(1)};
                db.update(TABLE_NAME, values, selection, selectionArgs);
                break;

            default:
                throw new IllegalArgumentException("Unknow URI " + uri);
        }

        return count;
    }

    private static class DatabaseHelper extends SQLiteOpenHelper {
        Context mContext;

        DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
            this.mContext = context;
        }

        @Override
        public void onCreate(SQLiteDatabase db) {

            db.execSQL(CREATE_TABLE);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            //Log.d(TAG, "db table onUpgrade: newVersion=" + newVersion + ", oldVersion=" + oldVersion);
            if (newVersion > oldVersion && newVersion == 5) {


                db.execSQL("ALTER TABLE " + TABLE_NAME
                        + " ADD COLUMN " + DVRHosts.DVR.UUID + " TEXT NOT NULL" + " DEFAULT ''");

                db.execSQL("ALTER TABLE " + TABLE_NAME
                        + " ADD COLUMN " + DVRHosts.DVR.VERSION + " TEXT NOT NULL" + " DEFAULT ''");
            }
            else if (newVersion > oldVersion && oldVersion == 5 && newVersion == 7) {
                db.execSQL("ALTER TABLE " + TABLE_NAME
                        + " ADD COLUMN " + DVRHosts.DVR.TYPE + " TEXT NOT NULL" + " DEFAULT ''");
            }
            else if (newVersion > oldVersion && oldVersion == 6 && newVersion == 7) {
                //do nothing

            }
            else if (newVersion > oldVersion && oldVersion == 7 && newVersion == 8) {
                //do nothing
                db.execSQL("ALTER TABLE " + TABLE_NAME
                        + " ADD COLUMN " + DVRHosts.DVR.INSIDE_ID + " TEXT NOT NULL" + " DEFAULT ''");
                this.addValueForInsideId(db);
            }
            else if (oldVersion == 8) {
                this.addValueForInsideId(db);
            }
            else {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
                onCreate(db);
            }
        }

        void addValueForInsideId(SQLiteDatabase db) {
            Cursor cursor = db.query(TABLE_NAME, null, null, null, null, null, null);
            if (cursor != null) {
                while (cursor.moveToNext())
                {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DVRHosts.DVR._ID));
                    ContentValues values = new ContentValues();
                    values.put(DVRHosts.DVR.INSIDE_ID, String.valueOf(id));
                    values.put(DVRHosts.DVR.NAME, cursor.getString(2));
                    values.put(DVRHosts.DVR.HOST, cursor.getString(3));
                    values.put(DVRHosts.DVR.PORT, cursor.getString(4));
                    values.put(DVRHosts.DVR.USER, cursor.getString(5));
                    values.put(DVRHosts.DVR.PASSWORD, cursor.getString(6));

                    db.update(TABLE_NAME, values, DVRHosts.DVR._ID + "=?", new String[]{String.valueOf(id)});
                }
//                cursor.close();
            }
        }
    }
}
