package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "biller_info")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillerInfo {
    
    @Id
    @Column(length = 14)
    private String billerId;
    
    @Column(nullable = false)
    private String billerName;
    
    private String billerAliasName;
    
    private String billerCategory;
    
    private String billerAdhoc;
    
    private String billerCoverage;
    
    private String billerFetchRequirement;
    
    private String billerPaymentExactness;
    
    private String billerSupportBillValidation;
    
    @OneToMany(mappedBy = "billerInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BillerInputParam> billerInputParams;
    
    private String billerAmountOptions;
    
    @OneToMany(mappedBy = "billerInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BillerPaymentMode> billerPaymentModes;
    
    private String rechargeAmountInValidationRequest;
    
    private Boolean supportPendingStatus;
    
    private Boolean supportDeemed;
    
    private String billerTimeout;
    
    @OneToMany(mappedBy = "billerInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BillerPaymentChannel> billerPaymentChannels;
    
    @Column(columnDefinition = "TEXT")
    private String billerAdditionalInfo;
    
    @Column(columnDefinition = "TEXT")
    private String billerAdditionalInfoPayment;
    
    @Column(columnDefinition = "TEXT")
    private String planAdditionalInfo;
    
    private String planMdmRequirement;
    
    private String billerResponseType;
    
    private String billerStatus;
    
    @Column(columnDefinition = "TEXT")
    private String rawResponse;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
