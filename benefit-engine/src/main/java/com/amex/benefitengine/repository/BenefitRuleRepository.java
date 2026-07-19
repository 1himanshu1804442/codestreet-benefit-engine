package com.amex.benefitengine.repository;

import com.amex.benefitengine.model.BenefitRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BenefitRuleRepository extends JpaRepository<BenefitRule, Long> {
    List<BenefitRule> findByTargetCategory(String targetCategory);
}
