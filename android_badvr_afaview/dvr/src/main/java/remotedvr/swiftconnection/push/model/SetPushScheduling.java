package remotedvr.swiftconnection.push.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "SetPushScheduling")
public class SetPushScheduling {

    @JacksonXmlProperty(localName = "DeviceToken", isAttribute = true)
    public String deviceToken;

    @JacksonXmlProperty(localName = "PushType", isAttribute = true)
    public String pushType;

    @JacksonXmlProperty(localName = "EditType", isAttribute = true)
    public String editType;

    @JacksonXmlProperty(localName = "ID", isAttribute = true)
    public Integer id;

    @JacksonXmlProperty(localName = "Enable", isAttribute = true)
    public Boolean enable;

    @JacksonXmlProperty(localName = "Name", isAttribute = true)
    public String name;

    @JacksonXmlProperty(localName = "WeekDay", isAttribute = true)
    public Integer weekDay;

    @JacksonXmlProperty(localName = "Begin", isAttribute = true)
    public Long begin;

    @JacksonXmlProperty(localName = "End", isAttribute = true)
    public Long end;

    @JacksonXmlProperty(localName = "System", isAttribute = true)
    public Integer system;

    @JacksonXmlProperty(localName = "VLoss", isAttribute = true)
    public Integer vLoss;

    @JacksonXmlProperty(localName = "Motion", isAttribute = true)
    public Integer motion;

    @JacksonXmlProperty(localName = "Sensor", isAttribute = true)
    public Integer sensor;

    @JacksonXmlProperty(localName = "Tamper", isAttribute = true)
    public Integer tamper;

    @JacksonXmlProperty(localName = "Home", isAttribute = true)
    public Integer home;

    @JacksonXmlProperty(localName = "Night", isAttribute = true)
    public Integer night;

    @JacksonXmlProperty(localName = "Alarm", isAttribute = true)
    public Integer alarm;

    @JacksonXmlProperty(localName = "RulesLine", isAttribute = true)
    public Integer rulesLine;

    @JacksonXmlProperty(localName = "RulesField", isAttribute = true)
    public Integer rulesField;

    @JacksonXmlProperty(localName = "CountingIn", isAttribute = true)
    public Integer countingIn;

    @JacksonXmlProperty(localName = "CountingOut", isAttribute = true)
    public Integer countingOut;

}
