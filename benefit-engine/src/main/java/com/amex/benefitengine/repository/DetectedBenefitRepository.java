package com.amex.benefitengine.repository;

import com.amex.benefitengine.model.DetectedBenefit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DetectedBenefitRepository extends JpaRepository<DetectedBenefit, Long> {
    List<DetectedBenefit> findByTransactionId(Long transactionId);
}
