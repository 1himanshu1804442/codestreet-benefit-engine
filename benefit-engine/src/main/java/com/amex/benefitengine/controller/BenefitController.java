package com.amex.benefitengine.controller;

import com.amex.benefitengine.model.DetectedBenefit;
import com.amex.benefitengine.model.Transaction;
import com.amex.benefitengine.repository.DetectedBenefitRepository;
import com.amex.benefitengine.repository.TransactionRepository;
import com.amex.benefitengine.service.BenefitDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow localhost frontend during hackathon demo
@RequiredArgsConstructor
@Slf4j
public class BenefitController {

    private final TransactionRepository transactionRepository;
    private final DetectedBenefitRepository detectedBenefitRepository;
    private final BenefitDetectionService benefitDetectionService;

    @GetMapping("/transactions")
    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }

    @GetMapping("/benefits")
    public List<DetectedBenefit> getDetectedBenefits() {
        return detectedBenefitRepository.findAll();
    }

    @PostMapping("/transactions")
    public Transaction processTransaction(@RequestBody Transaction transaction) {
        log.info("Processing transaction for merchant='{}', amount={}", transaction.getMerchantName(), transaction.getAmount());
        Transaction saved = transactionRepository.save(transaction);
        benefitDetectionService.evaluateTransaction(saved);
        return saved;
    }

    @PostMapping("/claims/{benefitId}")
    public String submitClaim(@PathVariable Long benefitId) {
        DetectedBenefit benefit = detectedBenefitRepository.findById(benefitId)
                .orElseThrow(() -> {
                    log.warn("Claim requested for missing benefit ID {}", benefitId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Benefit not found: " + benefitId);
                });

        benefit.setStatus("CLAIMED");
        detectedBenefitRepository.save(benefit);
        log.info("Marked benefit ID {} as CLAIMED", benefitId);

        return "Claim submitted successfully for benefit ID: " + benefitId;
    }
}