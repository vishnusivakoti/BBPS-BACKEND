package com.OneIndiaPay.dto;

import lombok.Data;
import javax.xml.bind.annotation.*;
import java.util.List;

@Data
@XmlRootElement(name = "planDetailsRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class PlanPullRequest {
    
    @XmlElement(name = "billerId")
    private List<String> billerId;
}
