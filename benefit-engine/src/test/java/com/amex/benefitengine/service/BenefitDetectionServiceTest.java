package com.amex.benefitengine.service;

import com.amex.benefitengine.model.BenefitRule;
import com.amex.benefitengine.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class BenefitDetectionServiceTest {

    private BenefitDetectionService service;

    @BeforeEach
    public void setup() {
        // We only test the pure logic, no Spring context needed for this unit test
        service = new BenefitDetectionService(null, null);
    }

    @Test
    public void testIsEligible_Success() {
        Transaction tx = new Transaction();
        tx.setAmount(new BigDecimal("1200.00"));
        tx.setTransactionDate(LocalDateTime.now().minusDays(10));

        BenefitRule rule = new BenefitRule();
        rule.setMinAmount(new BigDecimal("100.00"));
        rule.setMaxDaysSinceTransaction(90);

        assertTrue(service.isEligible(tx, rule), "Transaction should be eligible");
    }

    @Test
    public void testIsEligible_FailsAmountRule() {
        Transaction tx = new Transaction();
        tx.setAmount(new BigDecimal("50.00"));
        tx.setTransactionDate(LocalDateTime.now().minusDays(10));

        BenefitRule rule = new BenefitRule();
        rule.setMinAmount(new BigDecimal("100.00"));
        rule.setMaxDaysSinceTransaction(90);

        assertFalse(service.isEligible(tx, rule), "Transaction should fail due to low amount");
    }

    @Test
    public void testIsEligible_FailsTimeWindowRule() {
        Transaction tx = new Transaction();
        tx.setAmount(new BigDecimal("1200.00"));
        tx.setTransactionDate(LocalDateTime.now().minusDays(100)); // 100 days ago

        BenefitRule rule = new BenefitRule();
        rule.setMinAmount(new BigDecimal("100.00"));
        rule.setMaxDaysSinceTransaction(90); // Max 90 days

        assertFalse(service.isEligible(tx, rule), "Transaction should fail due to expired time window");
    }
}
