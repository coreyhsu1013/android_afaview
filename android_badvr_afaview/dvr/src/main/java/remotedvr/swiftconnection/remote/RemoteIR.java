package remotedvr.swiftconnection.remote;

import android.util.Log;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RemoteIR extends RemoteControl {

    public RemoteIR(String baseUrl, String user, String password) {
        super(baseUrl, user, password);
    }

    private String toCommand(int code) {
        return "cmd:" + Integer.toString(code);
    }

    public void send(IRCommand command) {
        if (command == null)
            throw new NullPointerException("command NULL");

        switch (command) {
            case Record:
            case Lock:
            case _1:
            case _2:
            case _3:
            case _4:
            case _5:
            case _6:
            case _7:
            case _8:
            case _9:
            case _0:
            case _l0Plus:
            case MenuPause:
            case Escape:
            case UpSlow:
            case DownStop:
            case LeftRewind:
            case RightForward:
            case EnterMode:
            case Play:
            case Preset:
            case PIP:
            case OSD:
            case Auto:
            case IrisOpen:
            case Zoom:
            case PTZ:
            case Tour:
            case IrisClose:
            case _2x2:
            case _3x3:
            case _13ch:
            case _4x4:
            case Mute:
                m_service.request(toCommand(command.getCode())).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        //http://ip:port/cgi-bin/ir.cgi?cmd=irValue
                        Log.e("", "");
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Log.e("", "");
                    }
                });
                return;
        }

        throw new RuntimeException("not supported command: " + command.getCode());
    }


}
