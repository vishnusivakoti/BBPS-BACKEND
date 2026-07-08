package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillerSummary {
    private String billerId;
    private String billerName;
    private String billerCategory;
    private List<InputParam> inputParams;
    
    public BillerSummary(String billerId, String billerName, String billerCategory) {
        this.billerId = billerId;
        this.billerName = billerName;
        this.billerCategory = billerCategory;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InputParam {
        private String paramName;
        private String dataType;
        private Boolean isOptional;
        private Integer minLength;
        private Integer maxLength;
    }
}
