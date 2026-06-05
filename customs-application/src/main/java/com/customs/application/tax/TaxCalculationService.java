package com.customs.application.tax;

import com.customs.common.exception.BusinessException;
import com.customs.domain.declaration.entity.DeclarationGoods;
import com.customs.domain.declaration.repository.DeclarationGoodsRepository;
import com.customs.domain.tax.entity.RcepOriginCertificate;
import com.customs.domain.tax.entity.RcepRule;
import com.customs.domain.tax.entity.TaxCalculationRecord;
import com.customs.domain.tax.repository.RcepOriginCertificateRepository;
import com.customs.domain.tax.repository.RcepRuleRepository;
import com.customs.domain.tax.repository.TaxCalculationRecordRepository;
import com.customs.infrastructure.tax.ExchangeRateClient;
import com.customs.infrastructure.tax.TaxRateClient;
import com.customs.infrastructure.tax.dto.TaxRateInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TaxCalculationService {

    private static final Logger log = LoggerFactory.getLogger(TaxCalculationService.class);

    private final ExchangeRateClient exchangeRateClient;
    private final TaxRateClient taxRateClient;
    private final RcepRuleRepository rcepRuleRepository;
    private final TaxCalculationRecordRepository taxCalculationRecordRepository;
    private final DeclarationGoodsRepository declarationGoodsRepository;
    private final RcepOriginCertificateRepository originCertificateRepository;

    public TaxCalculationService(ExchangeRateClient exchangeRateClient,
                                 TaxRateClient taxRateClient,
                                 RcepRuleRepository rcepRuleRepository,
                                 TaxCalculationRecordRepository taxCalculationRecordRepository,
                                 DeclarationGoodsRepository declarationGoodsRepository,
                                 RcepOriginCertificateRepository originCertificateRepository) {
        this.exchangeRateClient = exchangeRateClient;
        this.taxRateClient = taxRateClient;
        this.rcepRuleRepository = rcepRuleRepository;
        this.taxCalculationRecordRepository = taxCalculationRecordRepository;
        this.declarationGoodsRepository = declarationGoodsRepository;
        this.originCertificateRepository = originCertificateRepository;
    }

    @Transactional
    public TaxCalculationRecord calculate(UUID goodsId) {
        DeclarationGoods goods = declarationGoodsRepository.findById(goodsId)
                .orElseThrow(() -> new BusinessException("Declaration goods not found: " + goodsId));

        String hsCode = goods.getHsCode();
        String originCountry = goods.getOriginCountry();
        String currency = goods.getCurrency();
        BigDecimal goodsValue = goods.getTotalPrice();

        if (hsCode == null || hsCode.isBlank()) {
            throw new BusinessException("HS code is required for tax calculation");
        }
        if (originCountry == null || originCountry.isBlank()) {
            throw new BusinessException("Origin country is required for tax calculation");
        }

        BigDecimal exchangeRate = exchangeRateClient.getRate(currency != null ? currency : "USD", "CNY");
        BigDecimal goodsValueCny = goodsValue.multiply(exchangeRate).setScale(4, RoundingMode.HALF_UP);

        TaxRateInfo taxRateInfo = taxRateClient.getTaxRate(hsCode);
        BigDecimal mfnRate = taxRateInfo.getMfnRate();

        RcepRule applicableRule = findApplicableRcepRule(hsCode, originCountry);
        boolean rcepApplicable = applicableRule != null;
        BigDecimal appliedDutyRate = rcepApplicable ? applicableRule.getPreferentialRate() : mfnRate;

        BigDecimal dutyAmount = goodsValueCny.multiply(appliedDutyRate).setScale(4, RoundingMode.HALF_UP);
        BigDecimal vatRate = taxRateInfo.getVatRate();
        BigDecimal vatBase = goodsValueCny.add(dutyAmount);
        BigDecimal vatAmount = vatBase.multiply(vatRate).setScale(4, RoundingMode.HALF_UP);

        BigDecimal consumptionTaxRate = taxRateInfo.getConsumptionTaxRate();
        BigDecimal consumptionTaxAmount = BigDecimal.ZERO;
        if (consumptionTaxRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal consumptionBase = goodsValueCny.add(dutyAmount);
            BigDecimal divisor = BigDecimal.ONE.subtract(consumptionTaxRate);
            consumptionTaxAmount = consumptionBase.divide(divisor, 4, RoundingMode.HALF_UP)
                    .multiply(consumptionTaxRate).setScale(4, RoundingMode.HALF_UP);
        }

        BigDecimal totalTax = dutyAmount.add(vatAmount).add(consumptionTaxAmount);

        TaxCalculationRecord record = TaxCalculationRecord.builder()
                .declarationGoodsId(goodsId)
                .hsCode(hsCode)
                .originCountry(originCountry)
                .destinationCountry("CN")
                .goodsValue(goodsValue)
                .goodsCurrency(currency != null ? currency : "USD")
                .exchangeRate(exchangeRate)
                .goodsValueCny(goodsValueCny)
                .mfnDutyRate(mfnRate)
                .rcepApplicable(rcepApplicable)
                .appliedDutyRate(appliedDutyRate)
                .dutyAmount(dutyAmount)
                .vatRate(vatRate)
                .vatAmount(vatAmount)
                .consumptionTaxRate(consumptionTaxRate)
                .consumptionTaxAmount(consumptionTaxAmount)
                .totalTax(totalTax)
                .calculationDate(LocalDate.now())
                .rcepRuleId(rcepApplicable ? applicableRule.getId() : null)
                .build();

        TaxCalculationRecord saved = taxCalculationRecordRepository.save(record);

        goods.setDutyRate(appliedDutyRate);
        goods.setDutyAmount(dutyAmount);
        goods.setTaxRate(vatRate);
        goods.setTaxAmount(vatAmount);
        declarationGoodsRepository.save(goods);

        return saved;
    }

    @Transactional
    public List<TaxCalculationRecord> calculateForDeclaration(UUID declarationId) {
        List<DeclarationGoods> goodsList = declarationGoodsRepository.findByDeclarationIdOrderByGoodsNo(declarationId);
        return goodsList.stream()
                .map(goods -> calculate(goods.getId()))
                .toList();
    }

    public Optional<TaxCalculationRecord> getLatestCalculation(UUID goodsId) {
        return taxCalculationRecordRepository.findTopByDeclarationGoodsIdOrderByCreatedAtDesc(goodsId);
    }

    public RcepRule findApplicableRcepRule(String hsCode, String originCountry) {
        List<RcepRule> rules = rcepRuleRepository.findApplicableRules(
                hsCode, originCountry, "CN", LocalDate.now());
        return rules.isEmpty() ? null : rules.get(0);
    }

    public boolean checkRcepEligibility(String hsCode, String originCountry) {
        return findApplicableRcepRule(hsCode, originCountry) != null;
    }

    public boolean isOriginCertificateVerified(UUID goodsId) {
        Optional<RcepOriginCertificate> cert = originCertificateRepository.findByDeclarationGoodsId(goodsId);
        return cert.isPresent() && "VERIFIED".equals(cert.get().getVerificationStatus());
    }

    public RcepRule findApplicableRcepRuleWithCertVerification(UUID goodsId, String hsCode, String originCountry) {
        RcepRule rule = findApplicableRcepRule(hsCode, originCountry);
        if (rule == null) return null;

        if (!isOriginCertificateVerified(goodsId)) {
            log.warn("RCEP rule found for goods {} but origin certificate not verified, falling back to MFN rate", goodsId);
            return null;
        }
        return rule;
    }
}
