package com.amex.benefitengine.controller;

import com.amex.benefitengine.model.DetectedBenefit;
import com.amex.benefitengine.model.Transaction;
import com.amex.benefitengine.repository.DetectedBenefitRepository;
import com.amex.benefitengine.repository.TransactionRepository;
import com.amex.benefitengine.service.BenefitDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow localhost frontend
@RequiredArgsConstructor
public class BenefitController {

    private final TransactionRepository transactionRepository;
    private final DetectedBenefitRepository detectedBenefitRepository;
    private final BenefitDetectionService benefitDetectionService;

    // List Transactions
    @GetMapping("/transactions")
    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }

    // List Detected Benefits
    @GetMapping("/benefits")
    public List<DetectedBenefit> getDetectedBenefits() {
        return detectedBenefitRepository.findAll();
    }

    // Submit mock transaction via REST (mocking a webhook/Kafka message)
    @PostMapping("/transactions")
    public Transaction processTransaction(@RequestBody Transaction transaction) {
        Transaction saved = transactionRepository.save(transaction);
        // Synchronously run detection for the hackathon MVP
        benefitDetectionService.evaluateTransaction(saved);
        return saved;
    }

    // Submit Claim
    @PostMapping("/claims/{benefitId}")
    public String submitClaim(@PathVariable Long benefitId) {
        DetectedBenefit benefit = detectedBenefitRepository.findById(benefitId)
            .orElseThrow(() -> new RuntimeException("Benefit not found"));
        
        benefit.setStatus("CLAIMED");
        detectedBenefitRepository.save(benefit);
        
        return "Claim submitted successfully for benefit ID: " + benefitId;
    }
}
