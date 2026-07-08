package com.OneIndiaPay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    private Long id;
    private LocalDateTime createdAt;
    private String billerName;
    private String consumerNumber;
    private String txnRefId;
    private String requestId;
    private String respAmount;
    private String paymentMode;
    private String responseCode;
    private String responseReason;
}
