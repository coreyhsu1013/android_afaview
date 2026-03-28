package remotedvr.swiftconnection.p2p;

/**
 * Created by -_____- on 2018/3/3.
 */

public enum P2PApi {
    TUTK,
    O2M,
    ALL;

    public static P2PApi fromInteger(int value) {
        switch(value) {
            case 0:
                return TUTK;
            case 1:
                return O2M;
            case 2:
                return ALL;
        }
        return null;
    }
}
