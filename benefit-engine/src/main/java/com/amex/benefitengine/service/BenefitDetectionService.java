package com.amex.benefitengine.service;

import com.amex.benefitengine.model.BenefitRule;
import com.amex.benefitengine.model.DetectedBenefit;
import com.amex.benefitengine.model.Transaction;
import com.amex.benefitengine.repository.BenefitRuleRepository;
import com.amex.benefitengine.repository.DetectedBenefitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BenefitDetectionService {

    private final BenefitRuleRepository benefitRuleRepository;
    private final DetectedBenefitRepository detectedBenefitRepository;
    private final GeminiService geminiService;

    public Optional<DetectedBenefit> evaluateTransaction(Transaction transaction) {
        if (transaction == null) {
            log.warn("Skipping benefit evaluation because transaction is null");
            return Optional.empty();
        }
        log.info("Evaluating transaction ID {} for benefits", transaction.getId());
        List<BenefitRule> rules = benefitRuleRepository.findByTargetCategory(transaction.getCategory());
        for (BenefitRule rule : rules) {
            if (isEligible(transaction, rule)) {
                log.info("Transaction {} is eligible for rule {}", transaction.getId(), rule.getId());
                DetectedBenefit benefit = new DetectedBenefit();
                benefit.setTransaction(transaction);
                benefit.setRule(rule);
                benefit.setStatus("UNCLAIMED");
                GeminiService.GeminiResponse geminiRes = geminiService.generateJustificationAndDraft(transaction, rule);
                benefit.setJustificationText(geminiRes.getJustificationText());
                benefit.setClaimDraft(geminiRes.getClaimDraft());
                return Optional.of(detectedBenefitRepository.save(benefit));
            }
        }
        log.info("No benefits found for transaction {}", transaction.getId());
        return Optional.empty();
    }

    public boolean isEligible(Transaction transaction, BenefitRule rule) {
        if (transaction == null || rule == null
                || transaction.getAmount() == null || rule.getMinAmount() == null
                || transaction.getTransactionDate() == null || rule.getMaxDaysSinceTransaction() == null) {
            return false;
        }
        if (transaction.getAmount().compareTo(rule.getMinAmount()) < 0) {
            return false;
        }
        // Reject expired transactions and future-dated anomalies.
        long daysSince = ChronoUnit.DAYS.between(transaction.getTransactionDate(), LocalDateTime.now());
        return daysSince >= 0 && daysSince <= rule.getMaxDaysSinceTransaction();
    }
}