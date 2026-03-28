package remotedvr.swiftconnection.dvr;

import android.provider.BaseColumns;

public class DVRHosts {
    public static final int NONE         = 0xff;
    public static final int ADD          = 0x01;
    public static final int DELETE       = 0x02;
    public static final int UPDATE       = 0x03;
    public static final int IMPORT = 0x04;
    
    public static final String MODE       = "mode";
    
    private DVRHosts(){}  
    

    public static final class DVR implements BaseColumns{  
        
        private DVR(){}

        public static final String INSIDE_ID  = "inside_id";
        public static final String NAME       = "name";  
        public static final String HOST       = "host";  
        public static final String PORT       = "port";  
        public static final String USER       = "user";  
        public static final String PASSWORD   = "password";
        public static final String TYPE = "method"; // dvr or onvif

        public static final String CHANNEL    = "channel";
        public static final String UUID       = "uuid";
        public static final String VERSION    = "version";
    }
}
