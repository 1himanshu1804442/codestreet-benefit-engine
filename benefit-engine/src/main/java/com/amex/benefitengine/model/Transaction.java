package com.amex.benefitengine.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId; // Mocked to single user
    private String merchantName;
    private String category; // e.g. ELECTRONICS, TRAVEL, FOOD
    private BigDecimal amount;
    private LocalDateTime transactionDate;
}
