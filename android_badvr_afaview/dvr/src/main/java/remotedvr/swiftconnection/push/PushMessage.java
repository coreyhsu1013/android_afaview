package remotedvr.swiftconnection.push;


import com.google.gson.Gson;

import java.util.Map;

import remotedvr.swiftconnection.Native.PushNotificationWatchType;


public class PushMessage {
    public String alert;
    public PushNotificationWatchType type;
    public long datetime;
    public int channel;
    public String uuid;


    public PushMessage(Map<String, String> data) {
        Gson gson = new Gson();

        //Set<String> keys = data.keySet();


        if (data.containsKey("channel")) {
            channel = Integer.valueOf(data.get("channel"));
        }
        if (data.containsKey("type")) {
            type = new PushNotificationWatchType(data.get("type"));
        }
        if (data.containsKey("datetime")) {
            datetime = Long.valueOf(data.get("datetime"));
        }
        if (data.containsKey("title")) {
            alert = data.get("title");
        }
        if (data.containsKey("uuid")) {
            uuid = data.get("uuid");
        }

        /*
        for (String s : keys) {
            Map<String, String> maps = gson.fromJson(data.get(s),
                    new TypeToken<Map<String, String>>() {
                    }.getType());

            if (maps.size() > 1) {
                type = new PushNotificationWatchType(maps.get("type"));
                datetime = Long.valueOf(maps.get("datetime"));
                channel = Integer.valueOf(maps.get("channel"));
                uuid = maps.get("uuid");
            } else {
                alert = maps.get("alert");
            }
        }*/
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("alert= ").append(alert).append("\n");
        sb.append("type= ").append(type).append("\n");
        sb.append("datetime= ").append(datetime).append("\n");
        sb.append("channel= ").append(channel).append("\n");
        return sb.toString();
    }
}
