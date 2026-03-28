package remotedvr.swiftconnection.remote;


public class MouseCommand {

    private static final int BeginCode_Start = 0x01;
    private static final int BeginCode_End   = 0x00;

    private static int compose(int beginCode, int offsetX, int offsetY, int buttonType) {
        return (beginCode << 24) + (offsetX << 16) + (offsetY << 8) + buttonType;
    }

    public static int click(MouseClick clickType) {
        if (clickType == null)
            throw new NullPointerException("clickType NULL");

        switch (clickType) {
            case LeftClick:
            case RightClick:
            case MiddleClick:
            case LeftDoubleClick:
                return compose(0, 0, 0, clickType.getCode());
        }
        throw new RuntimeException("not supported click: " + clickType.getCode());
    }

    public static int moveDirectionStart(Direction direction) {
        if (direction == null)
            throw new NullPointerException("direction NULL");

        switch (direction) {
            case Up:
            case Down:
            case Left:
            case LeftUp:
            case LeftDown:
            case Right:
            case RightUp:
            case RightDown:
                return compose(BeginCode_Start, direction.getCodeX(), direction.getCodeY(), 0);

        }
        throw new RuntimeException("unsupported direction: " + direction.name());
    }

    public static int moveDirectionEnd(Direction direction) {
        if (direction == null)
            throw new NullPointerException("direction NULL");

        switch (direction) {
            case Up:
            case Down:
            case Left:
            case LeftUp:
            case LeftDown:
            case Right:
            case RightUp:
            case RightDown:
                return compose(BeginCode_End, direction.getCodeX(), direction.getCodeY(), 0);

        }
        throw new RuntimeException("unsupported direction: " + direction.name());
    }


}
