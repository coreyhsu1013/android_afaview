package remotedvr.swiftconnection.push.model;


import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "GetPushScheduling")
public class GetPushScheduling {

    @JacksonXmlProperty(localName = "DeviceToken", isAttribute = true)
    public String deviceToken;

    @JacksonXmlProperty(localName = "PushType", isAttribute = true)
    public String pushType;

}
