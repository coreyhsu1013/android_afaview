package remotedvr.swiftconnection.Native;

public class PushNotificationWatchType {
    public static final int Type_Null = 0x0;
    public static final int Type_None = 0x1;
    public static final int Type_Live = 0x2;
    public static final int Type_Play = 0x3;
    
    protected int mType = Type_Null;
    
    public PushNotificationWatchType() {
        
    }
    
    public PushNotificationWatchType(String type) {
        parse(type);
    }
    
    public void parse(String type) {
        if (type.equalsIgnoreCase("none"))
            mType = Type_None;
        else if (type.equalsIgnoreCase("live"))
            mType = Type_Live;
        else if (type.equalsIgnoreCase("play"))
            mType = Type_Play;
        else
            mType = Type_Null;
    }
    
    public String toString() {
        switch (mType) {
        case Type_None:
            return "none";
        case Type_Live:
            return "live";
        case Type_Play:
            return "play";
        default:
            return "null";
        }
    }
    
    public int getType () {
        return mType;
    }
}
