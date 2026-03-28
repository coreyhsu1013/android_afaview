package remotedvr.swiftconnection.push;

public enum PushType {
    GOOGLE,
    BAIDU;

    public static PushType fromInteger(int value) {
        switch(value) {
            case 0:
                return GOOGLE;
            case 1:
                return BAIDU;
        }
        return null;
    }
}
