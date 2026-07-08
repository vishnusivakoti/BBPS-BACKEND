package com.OneIndiaPay.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "biller_input_params")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillerInputParam {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "biller_id", nullable = false)
    private BillerInfo billerInfo;
    
    @Column(nullable = false)
    private String paramName;
    
    private String dataType;
    
    private String isOptional;
    
    private String minLength;
    
    private String maxLength;
    
    private String visibility;
}
