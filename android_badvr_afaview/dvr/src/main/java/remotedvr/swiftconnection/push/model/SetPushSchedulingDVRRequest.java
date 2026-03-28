package remotedvr.swiftconnection.push.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import remotedvr.swiftconnection.push.model.base.PushRequest;


@JacksonXmlRootElement(localName = "DVR")
public class SetPushSchedulingDVRRequest extends PushRequest {

    @JacksonXmlProperty(localName = "SetPushScheduling")
    public SetPushScheduling value;
}
