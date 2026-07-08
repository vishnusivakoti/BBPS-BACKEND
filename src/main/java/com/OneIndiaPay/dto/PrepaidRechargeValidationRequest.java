package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrepaidRechargeValidationRequest {
    private String agentId;
    private String billerId;
    private String rechargeAmount;
    private String inputParam;
    private String isSpecial;
}
