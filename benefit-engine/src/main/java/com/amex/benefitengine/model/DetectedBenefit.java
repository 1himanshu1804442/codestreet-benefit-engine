package com.amex.benefitengine.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "detected_benefits")
@Data
@NoArgsConstructor
public class DetectedBenefit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "transaction_id")
    private Transaction transaction;
    
    @ManyToOne
    @JoinColumn(name = "rule_id")
    private BenefitRule rule;
    
    private String status; // UNCLAIMED, CLAIMED, DISMISSED
    
    @Column(columnDefinition = "TEXT")
    private String justificationText;
    
    @Column(columnDefinition = "TEXT")
    private String claimDraft;
}
