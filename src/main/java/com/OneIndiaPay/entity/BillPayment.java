package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bill_payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillPayment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private String billerId;
    
    private String billerName;
    
    @Column(nullable = false)
    private String responseCode;
    
    private String responseReason;
    
    @Column(unique = true)
    private String txnRefId;
    
    private String approvalRefNumber;
    
    private String txnRespType;
    
    private String requestId;
    
    @OneToMany(mappedBy = "billPayment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BillPaymentInputParam> inputParams;
    
    private String custConvFee;
    
    private String respAmount;
    
    private String respBillDate;
    
    private String respBillNumber;
    
    private String respBillPeriod;
    
    private String respCustomerName;
    
    private String respDueDate;
    
    private String customerMobile;
    
    private String paymentMode;
    
    @Column(columnDefinition = "TEXT")
    private String rawRequest;
    
    @Column(columnDefinition = "TEXT")
    private String rawResponse;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
