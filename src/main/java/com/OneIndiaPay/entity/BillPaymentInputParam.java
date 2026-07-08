package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bill_payment_input_params")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillPaymentInputParam {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_payment_id", nullable = false)
    private BillPayment billPayment;
    
    @Column(nullable = false)
    private String paramName;
    
    @Column(nullable = false)
    private String paramValue;
}
