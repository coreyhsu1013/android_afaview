package remotedvr.swiftconnection.remote;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import com.icatchinc.dvr.library.R;

import remotedvr.swiftconnection.Native.BaseNotificationActivity;

public abstract class RemoteMouseActivity extends BaseNotificationActivity {

    private RemoteMouse m_remoteMouse;
    private Handler m_handler = new Handler();

    View mMouse;
    View mCursor;
    View mLeftBtn;
    View mRightBtn;
    private Direction m_direction = Direction.None;

    public abstract RemoteMouse initializeRemoteMouse();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.page_mouse);

        this.m_remoteMouse = this.initializeRemoteMouse();

        mMouse = this.findViewById(R.id.mouse_circle_bg);
        mCursor = this.findViewById(R.id.mouse_cursor);
        mLeftBtn = this.findViewById(R.id.mouse_btn_left);
        mRightBtn = this.findViewById(R.id.mouse_btn_right);

        initLeftButton();
        initRightButton();
        initMouseBall();
//        VirtualControlActivity activity = (VirtualControlActivity) getActivity();
//        String host = activity.getDVRInfo(DVRHosts.DVR.HOST);
//        String port = activity.getDVRInfo(DVRHosts.DVR.PORT);
//        String user = activity.getDVRInfo(DVRHosts.DVR.USER);
//        String pass = activity.getDVRInfo(DVRHosts.DVR.PASSWORD);
//
//        String url = "http://" + host + ":" + port;
//        m_remoteControl = new RemoteMouse(url, user, pass);
    }

    private void initLeftButton() {
        mLeftBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (m_remoteMouse != null) {
                    m_remoteMouse.click(MouseClick.LeftClick);
                }
            }
        });
    }

    private void initRightButton() {
        mRightBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (m_remoteMouse != null) {
                    m_remoteMouse.click(MouseClick.RightClick);
                }
            }
        });
    }

    private void initMouseBall() {
        final MouseBallScrollGestureDetector m_ballScrollGestureDetector
                = new MouseBallScrollGestureDetector(this);
        m_ballScrollGestureDetector.setOnMouseGestureMoveListener(new OnMouseGestureMoveListener() {
            @Override
            public void onScroll(final Direction direction) {
                if (m_direction != direction) {
                    m_direction = direction;
                    m_handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (m_remoteMouse != null) {
                                m_remoteMouse.moveStart(direction);
                            }
                        }
                    }, 10);
                }
            }

            @Override
            public void onScrollStop() {
                final Direction direction = m_direction;
                m_handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (m_remoteMouse != null) {
                            m_remoteMouse.moveEnd(direction);
                        }
                    }
                }, 10);
                m_direction = Direction.None;
            }
        });

        mCursor.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                return m_ballScrollGestureDetector.onTouchEvent(motionEvent);
            }
        });
    }

//////////////////////////////////////////////////////////////////////////////////

    private interface OnMouseGestureMoveListener {
        void onScroll(Direction direction);

        void onScrollStop();
    }

    ////////////////////////////////////////////////////////////
    //
    // invert android y-axis coordinate
    //
    //
    // (0,0) ----> (x-axis)       (y-axis)
    //   |                          ^
    //   |                   =>     |
    //   v                          |
    // (y-axis)                   (0,0) ---> (x-axis)
    //
    ///////////////////////////////////////////////////////////

    private Direction determineDirection(float x1, float y1, float x2, float y2) {

        // covert coordinate, make (x1, y1) origin
        float _x2 = x2 - x1;
        float _y2 = y1 - y2; // reversed y

        double angle = Math.atan2(_x2, _y2) * 180 / Math.PI;
        if (angle < 0)
            angle += 360;

        Direction direction = Direction.None;
        if (angle > 337.5 || angle <= 22.5)
            direction = Direction.Right;
        else if (angle <= 67.5)
            direction = Direction.RightUp;
        else if (angle <= 112.5)
            direction = Direction.Up;
        else if (angle <= 157.5)
            direction = Direction.LeftUp;
        else if (angle <= 202.5)
            direction = Direction.Left;
        else if (angle <= 247.5)
            direction = Direction.LeftDown;
        else if (angle <= 292.5)
            direction = Direction.Down;
        else if (angle <= 337.5)
            direction = Direction.RightDown;

        //Log.d(TAG, "angle= " + angle + " (" + _x2 + ", " + _y2 + ")" + direction.name());
        return direction;
    }


    private class MouseBallScrollGestureDetector {

        private GestureDetector m_gestureDetector;

        private OnMouseGestureMoveListener m_gestureMoveListener;

        private Rect rC = new Rect();
        private Rect rM = new Rect();
        private Rect r = new Rect();
        float offsetX, offsetY;
        private boolean mMoving;

        MouseBallScrollGestureDetector(Context context) {
            m_gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            });
        }

        float cvt(float min, float max, float v, float offset) {
            if (v < min)
                v = min;
            else if (v > max)
                v = max;
            v -= offset;
            return v;
        }

        boolean onTouchEvent(MotionEvent ev) {
            switch (ev.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (r.isEmpty())
                        getWindow().getDecorView().findViewById(android.R.id.content).getGlobalVisibleRect(r);
                    if (rC.isEmpty()) {
                        mCursor.getGlobalVisibleRect(rC);
                        offsetX = rC.width() / (float) 2;
                        offsetY = rC.height() / (float) 2;
                    }
                    if (rM.isEmpty())
                        mMouse.getGlobalVisibleRect(rM);

                    mCursor.setX(cvt(rM.left, rM.right, ev.getRawX(), offsetX + r.left));
                    mCursor.setY(cvt(rM.top, rM.bottom, ev.getRawY(), offsetY + r.top));

                    mMoving = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    mCursor.setX(cvt(rM.left, rM.right, ev.getRawX(), offsetX + r.left));
                    mCursor.setY(cvt(rM.top, rM.bottom, ev.getRawY(), offsetY + r.top));

                    int[] pos = new int[2];
                    mCursor.getLocationOnScreen(pos);
                    pos[0] += offsetX;
                    pos[1] += offsetY;

                    Direction direction = determineDirection(rC.centerX(), rC.centerY(), pos[0], pos[1]);
                    if (m_gestureMoveListener != null)
                        m_gestureMoveListener.onScroll(direction);

                    mMoving = true;
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (mMoving && m_gestureMoveListener != null)
                        m_gestureMoveListener.onScrollStop();

                    mCursor.setX(rC.left - r.left);
                    mCursor.setY(rC.top - r.top);
                    return true;
            }
            return m_gestureDetector.onTouchEvent(ev);
        }

        void setOnMouseGestureMoveListener(OnMouseGestureMoveListener l) {
            m_gestureMoveListener = l;
        }
    }
}
