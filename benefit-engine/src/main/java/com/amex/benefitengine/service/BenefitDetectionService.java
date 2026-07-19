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

    /**
     * Evaluates a transaction against benefit rules and saves a DetectedBenefit if it qualifies.
     */
    public Optional<DetectedBenefit> evaluateTransaction(Transaction transaction) {
        log.info("Evaluating transaction ID {} for benefits", transaction.getId());

        List<BenefitRule> rules = benefitRuleRepository.findByTargetCategory(transaction.getCategory());
        
        for (BenefitRule rule : rules) {
            if (isEligible(transaction, rule)) {
                log.info("Transaction {} is eligible for rule {}", transaction.getId(), rule.getId());
                
                DetectedBenefit benefit = new DetectedBenefit();
                benefit.setTransaction(transaction);
                benefit.setRule(rule);
                benefit.setStatus("UNCLAIMED");
                
                // Call Gemini for human-readable explanation
                GeminiService.GeminiResponse geminiRes = geminiService.generateJustificationAndDraft(transaction, rule);
                benefit.setJustificationText(geminiRes.getJustificationText());
                benefit.setClaimDraft(geminiRes.getClaimDraft());
                
                return Optional.of(detectedBenefitRepository.save(benefit));
            }
        }
        
        log.info("No benefits found for transaction {}", transaction.getId());
        return Optional.empty();
    }

    /**
     * The core rules engine logic.
     */
    public boolean isEligible(Transaction transaction, BenefitRule rule) {
        // Rule 1: Check Amount
        if (transaction.getAmount().compareTo(rule.getMinAmount()) < 0) {
            return false;
        }

        // Rule 2: Check Time Window
        long daysSince = ChronoUnit.DAYS.between(transaction.getTransactionDate(), LocalDateTime.now());
        if (daysSince > rule.getMaxDaysSinceTransaction()) {
            return false;
        }

        return true;
    }
}
