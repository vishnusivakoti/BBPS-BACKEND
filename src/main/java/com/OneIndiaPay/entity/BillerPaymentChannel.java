package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "biller_payment_channels")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillerPaymentChannel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "biller_id", nullable = false)
    private BillerInfo billerInfo;
    
    @Column(nullable = false)
    private String paymentChannelName;
    
    private String minAmount;
    
    private String maxAmount;
}
