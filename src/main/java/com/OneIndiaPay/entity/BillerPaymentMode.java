package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "biller_payment_modes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillerPaymentMode {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "biller_id", nullable = false)
    private BillerInfo billerInfo;
    
    @Column(nullable = false)
    private String paymentModeName;
    
    private String minAmount;
    
    private String maxAmount;
}
