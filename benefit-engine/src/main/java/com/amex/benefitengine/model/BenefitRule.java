package com.amex.benefitengine.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "benefit_rules")
@Data
@NoArgsConstructor
public class BenefitRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String benefitType; // PURCHASE_PROTECTION, TRAVEL_DELAY
    private String targetCategory; // ELECTRONICS, TRAVEL
    private BigDecimal minAmount;
    private Integer maxDaysSinceTransaction;
}
