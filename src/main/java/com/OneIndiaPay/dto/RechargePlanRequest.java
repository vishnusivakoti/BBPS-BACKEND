package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RechargePlanRequest {
    private String billerId;
    private String circle;
}
