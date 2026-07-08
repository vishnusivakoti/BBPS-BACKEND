package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bill_fetch_input_params")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillFetchInputParam {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_fetch_id", nullable = false)
    private BillFetch billFetch;
    
    @Column(nullable = false)
    private String paramName;
    
    @Column(nullable = false)
    private String paramValue;
}
