package com.amex.benefitengine.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims")
@Data
@NoArgsConstructor
public class Claim {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "detected_benefit_id")
    private DetectedBenefit detectedBenefit;
    
    private String status; // SUBMITTED, APPROVED
    private LocalDateTime submissionDate;
}
