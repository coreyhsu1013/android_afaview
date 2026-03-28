package remotedvr.swiftconnection.dvr;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import android.util.Log;

import com.icatchinc.dvr.library.R;

import java.util.HashMap;

import remotedvr.swiftconnection.Notification.NotifDatabaseHelper;
import remotedvr.swiftconnection.Notification.Notification;


public class NotifyProvider extends ContentProvider {

    private static final String TAG = "__NotifProvider__";

    private static final int NOTIF_ID = 0xA0;
    private static final int NOTIF_UUID = 0xA1;
    private static final int NOTIF_NONE = 0xA2;

    private static HashMap<String, String> sNotifMap;

    private UriMatcher sUriMatcher;
    public NotifDatabaseHelper mOpenHelper;


    public static final String NOTIF_PATH = "notif";
    public static final String NOTIF_PATH_UUID = "notif/uuid";
    public static final String NOTIF_CONTENT_TYPE = "vnd.android.cursor.dir/notif";
    public static final String NOTIF_CONTENT_TYPE_ITEM = "vnd.android.cursor.item/notif";
    public static final String NOTIF_CONTENT_TYPE_ITEM_UUID = "vnd.android.cursor.item/notif/uuid";
    protected Uri NOTIF_CONTENT_URI;
    protected String NOTIF_AUTHORITY;

    @Override
    public boolean onCreate() {
        mOpenHelper = new NotifDatabaseHelper(getContext());

        NOTIF_AUTHORITY = getContext().getResources().getString(R.string.NotifProviderAuthority);
        NOTIF_CONTENT_URI = Uri.parse("content://" + NOTIF_AUTHORITY + "/" + NOTIF_PATH);

        sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
        sUriMatcher.addURI(NOTIF_AUTHORITY, NOTIF_PATH + "/#", NOTIF_ID);        // match: content://remote.iWatchDVR.DVRProvider/notif/1
        // # -> number
        sUriMatcher.addURI(NOTIF_AUTHORITY, NOTIF_PATH_UUID + "/*", NOTIF_UUID);      // match: content://remote.iWatchDVR.DVRProvider/notif/uuid/0000-0000-0000
        // * -> any token
        sUriMatcher.addURI(NOTIF_AUTHORITY, NOTIF_PATH, NOTIF_NONE);                  // match: content://remote.iWatchDVR.DVRProvider/notif

        sNotifMap = new HashMap<>();
        sNotifMap.put(Notification._ID, Notification._ID);
        sNotifMap.put(Notification.ALERT, Notification.ALERT);
        sNotifMap.put(Notification.DATETIME, Notification.DATETIME);
        sNotifMap.put(Notification.UUID, Notification.UUID);
        sNotifMap.put(Notification.CH, Notification.CH);
        sNotifMap.put(Notification.URI, Notification.URI);
        sNotifMap.put(Notification.HOST, Notification.HOST);
        sNotifMap.put(Notification.PORT, Notification.PORT);
        sNotifMap.put(Notification.OP1, Notification.OP1);
        sNotifMap.put(Notification.OP2, Notification.OP2);

        return true;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {

        SQLiteDatabase db = mOpenHelper.getWritableDatabase();
        int count = 0;

        switch (sUriMatcher.match(uri)) {
            case NOTIF_ID:
                selection = Notification._ID + "=?";
                selectionArgs = new String[]{ uri.getPathSegments().get(1) };
                Log.d(TAG, "[delete] selection= " + selectionArgs[0]);
                count = db.delete(Notification.TABLE, selection, selectionArgs);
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

            case NOTIF_ID:
                return NOTIF_CONTENT_TYPE;

            case NOTIF_UUID:
                return NOTIF_CONTENT_TYPE_ITEM_UUID;

            case NOTIF_NONE:
                return NOTIF_CONTENT_TYPE;

            default:
                throw new IllegalArgumentException(TAG + "Uri IllegalArgument:" + uri);
        }
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {

        SQLiteDatabase db = mOpenHelper.getWritableDatabase();
        long rowId = db.insert(Notification.TABLE, DVRHosts.DVR.NAME, values);

        if (rowId > 0) {
            Uri _uri = ContentUris.withAppendedId(NOTIF_CONTENT_URI, rowId);
            getContext().getContentResolver().notifyChange(_uri, null);
            return _uri;
        }
        throw new SQLException("Failed to insert row into" + uri);
    }


    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs,
                        String sortOrder) {

        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();

        switch (sUriMatcher.match(uri)) {
            case NOTIF_NONE:
                projection = null;
                selection = null;
                selectionArgs = null;
                break;

            case NOTIF_ID:
                projection = null;
                selection = DVRHosts.DVR._ID + "=?";
                selectionArgs = new String[]{uri.getPathSegments().get(1)};
                break;

            case NOTIF_UUID:
                projection = null;
                selection = DVRHosts.DVR.UUID + "=?";
                selectionArgs = new String[]{uri.getLastPathSegment()};
                break;

            default:
                throw new IllegalArgumentException(TAG + "Unknown URI " + uri);
        }

        SQLiteDatabase db = mOpenHelper.getReadableDatabase();
        Cursor c = db.query(Notification.TABLE, projection, selection, selectionArgs, null, null, sortOrder);
        c.setNotificationUri(getContext().getContentResolver(), uri);
        return c;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        SQLiteDatabase db = mOpenHelper.getWritableDatabase();
        int count = 0;

        switch (sUriMatcher.match(uri)) {

            case NOTIF_ID:
                selection = DVRHosts.DVR._ID + "=?";
                selectionArgs = new String[]{uri.getPathSegments().get(1)};
                db.update(Notification.TABLE, values, selection, selectionArgs);
                break;

            default:
                throw new IllegalArgumentException("Unknow URI " + uri);
        }

        return count;
    }

}
