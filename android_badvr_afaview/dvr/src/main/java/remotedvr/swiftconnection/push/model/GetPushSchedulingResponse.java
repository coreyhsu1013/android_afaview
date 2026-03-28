package remotedvr.swiftconnection.push.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

@JacksonXmlRootElement(localName = "GetPushSchedulingResponse")
public class GetPushSchedulingResponse {

    @JacksonXmlProperty(localName = "Return", isAttribute = true)
    public Integer returnCode;

    @JacksonXmlProperty(localName = "Count", isAttribute = true)
    public Integer count;

    @JacksonXmlElementWrapper(useWrapping=false)
    @JacksonXmlProperty(localName = "Item")
    public List<GetPushSchedulingResponseItem> itemList;
}
