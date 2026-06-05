package com.customs.application.tax;

import com.customs.common.exception.BusinessException;
import com.customs.domain.tax.entity.RcepRule;
import com.customs.domain.tax.repository.RcepRuleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RcepRuleService {

    private final RcepRuleRepository rcepRuleRepository;

    public RcepRuleService(RcepRuleRepository rcepRuleRepository) {
        this.rcepRuleRepository = rcepRuleRepository;
    }

    public Page<RcepRule> listActiveRules(Pageable pageable) {
        return rcepRuleRepository.findByIsActiveTrue(pageable);
    }

    public RcepRule getRule(UUID id) {
        return rcepRuleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("RCEP rule not found: " + id));
    }

    @Transactional
    public RcepRule createRule(RcepRule rule) {
        return rcepRuleRepository.save(rule);
    }

    @Transactional
    public RcepRule updateRule(UUID id, RcepRule updated) {
        RcepRule existing = getRule(id);
        existing.setHsCodePrefix(updated.getHsCodePrefix());
        existing.setOriginCountry(updated.getOriginCountry());
        existing.setDestinationCountry(updated.getDestinationCountry());
        existing.setPreferentialRate(updated.getPreferentialRate());
        existing.setMfnRate(updated.getMfnRate());
        existing.setRuleOfOrigin(updated.getRuleOfOrigin());
        existing.setEffectiveDate(updated.getEffectiveDate());
        existing.setExpiryDate(updated.getExpiryDate());
        existing.setRcepAnnex(updated.getRcepAnnex());
        existing.setIsActive(updated.getIsActive());
        return rcepRuleRepository.save(existing);
    }

    @Transactional
    public void deleteRule(UUID id) {
        RcepRule rule = getRule(id);
        rule.setIsActive(false);
        rcepRuleRepository.save(rule);
    }

    @Transactional
    public List<RcepRule> importRules(List<RcepRule> rules) {
        return rcepRuleRepository.saveAll(rules);
    }
}
