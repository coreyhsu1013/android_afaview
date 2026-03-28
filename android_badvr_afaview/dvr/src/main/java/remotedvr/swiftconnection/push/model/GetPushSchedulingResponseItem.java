package remotedvr.swiftconnection.push.model;


import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.io.Serializable;

public class GetPushSchedulingResponseItem implements Serializable {

    private static final long serialVersionUID = 763949262L;

    @JacksonXmlProperty(localName = "ID", isAttribute = true)
    public Integer id = 0;

    @JacksonXmlProperty(localName = "Enable", isAttribute = true)
    public Boolean enable = false;

    @JacksonXmlProperty(localName = "Name", isAttribute = true)
    public String name = "";

    @JacksonXmlProperty(localName = "Begin", isAttribute = true)
    public Long begin = 0L;

    @JacksonXmlProperty(localName = "End", isAttribute = true)
    public Long end = 0L;

    @JacksonXmlProperty(localName = "WeekDay", isAttribute = true)
    public Integer weekDay = 0;

    @JacksonXmlProperty(localName = "System", isAttribute = true)
    public Integer system = 0;

    @JacksonXmlProperty(localName = "VLoss", isAttribute = true)
    public Integer vLoss = 0;

    @JacksonXmlProperty(localName = "Motion", isAttribute = true)
    public Integer motion = 0;

    @JacksonXmlProperty(localName = "Sensor", isAttribute = true)
    public Integer sensor = 0;

    @JacksonXmlProperty(localName = "Home", isAttribute = true)
    public Integer home = 0;

    @JacksonXmlProperty(localName = "Night", isAttribute = true)
    public Integer night = 0;

    @JacksonXmlProperty(localName = "Alarm", isAttribute = true)
    public Integer alarm = 0;

    @JacksonXmlProperty(localName = "RulesLine", isAttribute = true)
    public Integer rulesLine = 0;

    @JacksonXmlProperty(localName = "RulesField", isAttribute = true)
    public Integer rulesField = 0;

    @JacksonXmlProperty(localName = "CountingIn", isAttribute = true)
    public Integer countingIn = 0;

    @JacksonXmlProperty(localName = "CountingOut", isAttribute = true)
    public Integer countingOut = 0;

    @JacksonXmlProperty(localName = "Tamper", isAttribute = true)
    public Integer tamper = 0;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("id= ").append(id).append(", ");
        sb.append("enable= ").append(enable).append(", ");
        sb.append("name= ").append(name).append(", ");
        sb.append("begin= ").append(begin).append(", ");
        sb.append("end= ").append(end).append(", ");
        sb.append("weekDay= ").append(weekDay).append(", ");
        sb.append("system= ").append(system).append(", ");
        sb.append("vLoss= ").append(vLoss).append(", ");
        sb.append("motion= ").append(motion).append("\n");
        sb.append("sensor= ").append(sensor).append(", ");
        sb.append("home= ").append(home).append(", ");
        sb.append("night= ").append(night).append(", ");
        sb.append("alarm= ").append(alarm).append(", ");
        sb.append("rulesLine= ").append(rulesLine).append(", ");
        sb.append("rulesField= ").append(rulesField).append(", ");
        sb.append("countingIn= ").append(countingIn).append(", ");
        sb.append("countingOut= ").append(countingOut).append(", ");
        sb.append("tamper= ").append(tamper);
        return sb.toString();
    }
}
