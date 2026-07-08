package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "biller_response")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillerResponse {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_fetch_id", nullable = false)
    private BillFetch billFetch;
    
    @Column(nullable = false)
    private String billAmount;
    
    private String billNumber;
    
    private String billDate;
    
    private String billPeriod;
    
    private String customerName;
    
    private String dueDate;
    
    @Column(columnDefinition = "TEXT")
    private String amountOptions;
}
