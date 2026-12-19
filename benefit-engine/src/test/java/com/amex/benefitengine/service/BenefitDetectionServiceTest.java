package com.amex.benefitengine.service;

import com.amex.benefitengine.model.BenefitRule;
import com.amex.benefitengine.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BenefitDetectionServiceTest {

    private BenefitDetectionService service;

    @BeforeEach
    public void setup() {
        service = new BenefitDetectionService(null, null, null);
    }

    @Test
    public void testIsEligible_Success() {
        Transaction tx = new Transaction();
        tx.setAmount(new BigDecimal("1200.00"));
        tx.setTransactionDate(LocalDateTime.now().minusDays(10));
        BenefitRule rule = new BenefitRule();
        rule.setMinAmount(new BigDecimal("100.00"));
        rule.setMaxDaysSinceTransaction(90);
        assertTrue(service.isEligible(tx, rule));
    }

    @Test
    public void testIsEligible_ExactBoundarySucceeds() {
        Transaction tx = new Transaction();
        tx.setAmount(new BigDecimal("100.00"));
        tx.setTransactionDate(LocalDateTime.now().minusDays(90));
        BenefitRule rule = new BenefitRule();
        rule.setMinAmount(new BigDecimal("100.00"));
        rule.setMaxDaysSinceTransaction(90);
        assertTrue(service.isEligible(tx, rule));
    }

    @Test
    public void testIsEligible_FailsAmountRule() {
        Transaction tx = new Transaction();
        tx.setAmount(new BigDecimal("50.00"));
        tx.setTransactionDate(LocalDateTime.now().minusDays(10));
        BenefitRule rule = new BenefitRule();
        rule.setMinAmount(new BigDecimal("100.00"));
        rule.setMaxDaysSinceTransaction(90);
        assertFalse(service.isEligible(tx, rule));
    }

    @Test
    public void testIsEligible_FailsTimeWindowRule() {
        Transaction tx = new Transaction();
        tx.setAmount(new BigDecimal("1200.00"));
        tx.setTransactionDate(LocalDateTime.now().minusDays(100));
        BenefitRule rule = new BenefitRule();
        rule.setMinAmount(new BigDecimal("100.00"));
        rule.setMaxDaysSinceTransaction(90);
        assertFalse(service.isEligible(tx, rule));
    }

    @Test
    public void testIsEligible_RejectsNullOrFutureTransaction() {
        BenefitRule rule = new BenefitRule();
        rule.setMinAmount(new BigDecimal("100.00"));
        rule.setMaxDaysSinceTransaction(90);
        assertFalse(service.isEligible(null, rule));
        Transaction futureTx = new Transaction();
        futureTx.setAmount(new BigDecimal("500.00"));
        futureTx.setTransactionDate(LocalDateTime.now().plusDays(2));
        assertFalse(service.isEligible(futureTx, rule));
    }
}