package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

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
    
    private String billerCategory;
    
    private String billerAdhoc;
    
    private String billerFetchRequirement;
    
    private String billerCoverage;
    
    private String billerAcceptsAdhoc;
    
    private String billerPaymentModes;
    
    @Column(columnDefinition = "TEXT")
    private String billerResponseParams;
    
    @Column(columnDefinition = "TEXT")
    private String inputParams;
    
    @Column(columnDefinition = "TEXT")
    private String paymentChannels;
    
    @Column(columnDefinition = "TEXT")
    private String paymentAmountExactness;
    
    @Column(columnDefinition = "TEXT")
    private String rawResponse;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
