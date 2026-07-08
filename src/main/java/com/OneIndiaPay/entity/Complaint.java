package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaints")
@Data
public class Complaint {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "complaint_id")
    private String complaintId;
    
    @Column(name = "complaint_type")
    private String complaintType;
    
    @Column(name = "txn_ref_id")
    private String txnRefId;
    
    @Column(name = "complaint_desc", length = 500)
    private String complaintDesc;
    
    @Column(name = "complaint_disposition", length = 500)
    private String complaintDisposition;
    
    @Column(name = "customer_mobile")
    private String customerMobile;
    
    @Column(name = "from_date")
    private String fromDate;
    
    @Column(name = "to_date")
    private String toDate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ComplaintStatus status = ComplaintStatus.PENDING;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    public enum ComplaintStatus {
        PENDING, RESOLVED
    }
}