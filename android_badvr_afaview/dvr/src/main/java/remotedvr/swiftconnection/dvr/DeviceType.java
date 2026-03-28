
package remotedvr.swiftconnection.dvr;

public enum DeviceType {
    DVR(0, "DVR", "Maya_Mobile"),
    ONVIF(1, "ONVIF", "ONVIF"),
    UNKNOWN(2, "UNKNOWN", "UNKNOWN");

    private int m_id;
    private String m_string;
    private String m_module;

    DeviceType(int id, String string, String module) {
        m_id = id;
        m_string = string;
        m_module = module;
    }

    public static int getTotal() {
        return DeviceType.values().length - 1; // exclude 'unknown'
    }

    public int getId() {
        return m_id;
    }

    public String toString() {
        return m_string;
    }

    public String getModule() {
        return m_module;
    }

    public static DeviceType fromId(int id) {
        for (DeviceType obj : DeviceType.values()) {
            if (obj.m_id == id)
                return obj;
        }
        return null;
    }

    public static DeviceType fromString(String tag) {
        for (DeviceType obj : DeviceType.values()) {
            if (obj.m_string.equalsIgnoreCase(tag))
                return obj;
        }
        return null;
    }
}