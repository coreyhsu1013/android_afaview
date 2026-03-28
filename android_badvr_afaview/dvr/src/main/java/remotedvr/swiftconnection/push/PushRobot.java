package remotedvr.swiftconnection.push;


import android.app.Activity;

public class PushRobot {

    public PushRobot() {

    }

    public static PushMan NewInstance(Activity context, PushType pushType) {
        switch (pushType) {
            case GOOGLE:
                return new FCMPush(context);
            //case BAIDU:
            //    return new BaiduPush(context);
        }
        return null;
    }
}
