package remotedvr.swiftconnection.Notification;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Created by -_____- on 2018/2/28.
 */

public class NotifDatabaseHelper extends SQLiteOpenHelper {

    interface NotificationSql {
        String CreateTable = "CREATE TABLE IF NOT EXISTS " + Notification.TABLE + " ("
                + Notification._ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + Notification.ALERT + " TEXT,"
                + Notification.DATETIME + " INTEGER,"
                + Notification.UUID + " TEXT,"
                + Notification.CH + " INTEGER,"
                + Notification.URI + " TEXT,"
                + Notification.HOST + " TEXT,"
                + Notification.PORT + " TEXT,"
                + Notification.OP1 + " TEXT,"
                + Notification.OP2 + " TEXT"
                + "); ";
        String DropTable = "DROP TABLE IF EXISTS " + Notification.TABLE;
    }


    public NotifDatabaseHelper(Context context) {
        super(context, Notification.DATABASE, null, Notification.VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(NotificationSql.CreateTable);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (newVersion == 1) {
            db.execSQL(NotificationSql.DropTable);
            onCreate(db);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (newVersion > oldVersion) {
            db.execSQL(NotificationSql.DropTable);
            onCreate(db);
        }

        //Log.i(TAG, "db table onUpgrade: newVersion=" + newVersion + ", oldVersion=" + oldVersion);
            /*if (newVersion > oldVersion && newVersion == 5) {
                db.execSQL("ALTER TABLE " + TNAME
                        + " ADD COLUMN " + DVR.UUID + " TEXT NOT NULL" + " DEFAULT ''");

                db.execSQL("ALTER TABLE " + TNAME
                        + " ADD COLUMN " + DVR.VERSION + " TEXT NOT NULL" + " DEFAULT ''");
            }
            else if (newVersion > oldVersion && oldVersion == 5 && newVersion == 7) {
                db.execSQL("ALTER TABLE " + TNAME
                        + " ADD COLUMN " + DVR.METHOD + " TEXT NOT NULL" + " DEFAULT ''");
            }
            else if (newVersion > oldVersion && oldVersion == 6 && newVersion == 7) {
            	//do nothing

            }
            else {
                db.execSQL("DROP TABLE IF EXISTS " + TNAME);
                onCreate(db);
            }*/

    }
}