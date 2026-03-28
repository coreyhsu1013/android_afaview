package remotedvr.swiftconnection.Notification;

import android.provider.BaseColumns;

public interface Notification extends BaseColumns {

    // database
    String DATABASE = "notif.db";

    // table
    String TABLE = "tnotif";
    int    VERSION = 13;

    // columns
    String ALERT = "alert";
    String DATETIME = "datetime";
    String UUID = "uuid";
    String CH = "ch";
    String URI = "uri";
    String HOST = "host";
    String PORT = "port";
    String OP1 = "option1";        // for future use (reserved)
    String OP2 = "option2";        // for future use (reserved)

}
