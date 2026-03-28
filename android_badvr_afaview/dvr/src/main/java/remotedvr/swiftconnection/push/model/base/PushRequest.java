package remotedvr.swiftconnection.push.model.base;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "DVR")
public class PushRequest {

    @JacksonXmlProperty(localName = "Platform", isAttribute = true)
    public String platform;
}
