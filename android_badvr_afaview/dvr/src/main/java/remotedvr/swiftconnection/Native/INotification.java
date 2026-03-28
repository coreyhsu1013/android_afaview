package remotedvr.swiftconnection.Native;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import java.util.Vector;

public interface INotification {
    
    public static final String NotificationFromPeerError = "NPeerError";
    public static final String NotificationFromCloud     = "NlCoud";
    public static final String NotificationSender        = "NSender";
    public static final String NotificationId            = "NId";
    public static final String NotificationWatchType     = "NType";
    public static final String NotificationWatchDateTime = "NDateTime";
    public static final String NotificationWatchChannel  = "NChannel";
    public static final String NotificationAlert         = "NAlert";
    public static final String NotificationFinish        = "NFinish";
    //Andi025+ reconnect when socket crashed
    public static final String NotificationReconnect	= "NReconnect";

    Vector<AlertDialog> mNotifications = new Vector<AlertDialog>();
    
    void onNotificationConfirm(final Intent intent, Context context, @NonNull final Class<?> cls);
    void doNotification(Intent intent);
    
    int[] mState = null;
}
