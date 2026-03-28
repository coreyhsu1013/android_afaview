package remote.iWatchDVR.Badvr;

import com.google.firebase.messaging.RemoteMessage;
import com.icatchinc.dvr.Services.BaseFCMService;

public class FCMService extends BaseFCMService {
    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
    }
}