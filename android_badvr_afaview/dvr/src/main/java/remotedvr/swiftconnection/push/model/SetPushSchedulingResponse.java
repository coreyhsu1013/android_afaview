package remotedvr.swiftconnection.push.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "SetPushSchedulingResponse")
public class SetPushSchedulingResponse {

    @JacksonXmlProperty(localName = "Return", isAttribute = true)
    public Integer returnCode;
}
