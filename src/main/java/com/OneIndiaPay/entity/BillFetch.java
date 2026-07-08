package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bill_fetch")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillFetch {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private String billerId;
    
    private String billerName;
    
    private String responseCode;
    
    private String requestId;
    
    @OneToMany(mappedBy = "billFetch", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BillFetchInputParam> inputParams;
    
    @OneToOne(mappedBy = "billFetch", cascade = CascadeType.ALL, orphanRemoval = true)
    private BillerResponse billerResponse;
    
    @Column(columnDefinition = "TEXT")
    private String additionalInfo;
    
    @Column(columnDefinition = "TEXT")
    private String rawResponse;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
