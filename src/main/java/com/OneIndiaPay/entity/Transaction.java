package com.OneIndiaPay.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    private String billerId;
    
    private String billerName;
    
    private String transactionRefId;
    
    private String requestId;
    
    private String amount;
    
    private String customerMobile;
    
    private String consumerNumber;
    
    private String billNumber;
    
    private String paymentMode;
    
    private String paymentChannel;
    
    private String status;
    
    private String responseCode;
    
    private String responseMessage;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime transactionDate;
    
    @JsonIgnore
    @Column(columnDefinition = "TEXT")
    private String paymentResponse;
}
