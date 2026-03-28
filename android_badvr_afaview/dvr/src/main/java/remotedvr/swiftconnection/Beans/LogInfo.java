package remotedvr.swiftconnection.Beans;

import java.io.Serializable;

public class LogInfo implements Comparable<LogInfo>, Serializable {
    String type;
    long time;
    int channel;

    public LogInfo(String type, long time, int channel) {
        this.type = type;
        this.time = time;
        this.channel = channel;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public void setChannel(int channel) {
        this.channel = channel;
    }

    public String getType() {
        return type;
    }

    public long getTime() {
        return time;
    }

    public int getChannel() {
        return channel;
    }

    @Override
    public int compareTo(LogInfo logInfo) {
        if (this.time > logInfo.time) {
            return -1;
        }
        else if (this.time < logInfo.time) {
            return 1;
        }
        else {
            return 0;
        }
    }
}
