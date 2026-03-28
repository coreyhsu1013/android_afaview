package remotedvr.swiftconnection.remote;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.icatchinc.dvr.library.R;

import java.util.ArrayList;
import java.util.List;

import remotedvr.swiftconnection.Native.BaseNotificationActivity;

public abstract class RemoteIRActivity extends BaseNotificationActivity {

    private RemoteIR m_remoteIR;

    public abstract RemoteIR initializeRemoteIR();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.page_ir);
        initButtons();
        this.m_remoteIR = this.initializeRemoteIR();
    }

    private void initButtons() {

        class item {
            private String name;
            private IRCommand cmd;
            private item(String _name, IRCommand _cmd) {
                name = _name;
                cmd = _cmd;
            }
        }
        List<item> list = new ArrayList<>();

        list.add(new item("rec", IRCommand.Record));
        list.add(new item("lock", IRCommand.Lock));
        list.add(new item("01", IRCommand._1));
        list.add(new item("02", IRCommand._2));
        list.add(new item("03", IRCommand._3));
        list.add(new item("04", IRCommand._4));
        list.add(new item("05", IRCommand._5));
        list.add(new item("06", IRCommand._6));
        list.add(new item("07", IRCommand._7));
        list.add(new item("08", IRCommand._8));
        list.add(new item("09", IRCommand._9));
        list.add(new item("mute", IRCommand.Mute));
        list.add(new item("00", IRCommand._0));
        list.add(new item("10_plus", IRCommand._l0Plus));
        list.add(new item("menu_pause", IRCommand.MenuPause));
        list.add(new item("esc", IRCommand.Escape));
        list.add(new item("up_slow", IRCommand.UpSlow));
        list.add(new item("left_forward", IRCommand.LeftRewind));
        list.add(new item("enter_mode", IRCommand.EnterMode));
        list.add(new item("right_forward", IRCommand.RightForward));
        list.add(new item("down_stop", IRCommand.DownStop));
        list.add(new item("play", IRCommand.Play));
        list.add(new item("auto", IRCommand.Auto));
        list.add(new item("pip", IRCommand.PIP));
        list.add(new item("osd", IRCommand.OSD));
        list.add(new item("iris_open", IRCommand.IrisOpen));
        list.add(new item("zoom", IRCommand.Zoom));
        list.add(new item("tour", IRCommand.Tour));
        list.add(new item("iris_close", IRCommand.IrisClose));
        list.add(new item("4_divide", IRCommand._2x2));
        list.add(new item("ptz", IRCommand.PTZ));
        list.add(new item("9_divide", IRCommand._3x3));
        list.add(new item("13_divide", IRCommand._13ch));
        list.add(new item("16_divide", IRCommand._4x4));

        for (int i = 0; i < list.size(); i++) {
            String n = "btn_ir_" + list.get(i).name;
            String pkg = this.getPackageName();
            final IRCommand cmd = list.get(i).cmd;

            final Button btn = this.findViewById(getResources().getIdentifier(n, "id", pkg));
            if (btn != null) {
                btn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (m_remoteIR != null) {
                            m_remoteIR.send(cmd);
                        }
                    }
                });
            }
        }
    }
}
