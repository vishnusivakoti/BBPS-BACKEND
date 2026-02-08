package com.OneIndiaPay.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement(name = "billerInfoRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class BillerInfoRequest {
    
    @XmlElement(name = "billerId")
    private String billerId;
}
