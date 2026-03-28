package remotedvr.swiftconnection.push.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "DVR")
public class SetPushScedulingRequest {

    @JacksonXmlProperty(localName = "SetPushScheduling")
    public SetPushScheduling valje;
}
