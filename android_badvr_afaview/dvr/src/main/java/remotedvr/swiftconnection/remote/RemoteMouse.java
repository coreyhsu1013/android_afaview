package remotedvr.swiftconnection.remote;

import retrofit2.Call;
import retrofit2.Callback;

public class RemoteMouse extends RemoteControl {

    public RemoteMouse(String baseUrl, String user, String password) {
        super(baseUrl, user, password);
    }

    private String toCommand(int code) {
        return "mouse:" + Integer.toString(code);
    }


    public void moveStart(Direction direction) {
        m_service.mouse(toCommand(MouseCommand.moveDirectionStart(direction))).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, retrofit2.Response<Void> response) {

            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {

            }
        });
    }

    public void moveEnd(Direction direction) {
        m_service.mouse(toCommand(MouseCommand.moveDirectionEnd(direction))).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, retrofit2.Response<Void> response) {

            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {

            }
        });
    }

    public void click(MouseClick clickType) {
        m_service.mouse(toCommand(MouseCommand.click(clickType))).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, retrofit2.Response<Void> response) {

            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {

            }
        });
    }
}
