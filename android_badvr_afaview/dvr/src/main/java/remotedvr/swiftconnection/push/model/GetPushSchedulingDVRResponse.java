package remotedvr.swiftconnection.push.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import remotedvr.swiftconnection.push.model.base.PushResponse;


@JacksonXmlRootElement(localName = "DVR")
public class GetPushSchedulingDVRResponse extends PushResponse {

    @JacksonXmlProperty(localName = "GetPushSchedulingResponse")
    public GetPushSchedulingResponse value;
}
