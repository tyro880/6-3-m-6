package com.customs.application.tax;

import com.customs.common.exception.BusinessException;
import com.customs.domain.tax.entity.RcepOriginCertificate;
import com.customs.domain.tax.entity.RcepRule;
import com.customs.domain.tax.repository.RcepOriginCertificateRepository;
import com.customs.domain.tax.repository.RcepRuleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RcepOriginVerificationService {

    private static final Logger log = LoggerFactory.getLogger(RcepOriginVerificationService.class);

    private static final BigDecimal RVC_BUILD_DOWN_THRESHOLD = new BigDecimal("0.40");
    private static final BigDecimal RVC_BUILD_UP_THRESHOLD = new BigDecimal("0.40");

    private final RcepOriginCertificateRepository certificateRepository;
    private final RcepRuleRepository rcepRuleRepository;

    public RcepOriginVerificationService(RcepOriginCertificateRepository certificateRepository,
                                         RcepRuleRepository rcepRuleRepository) {
        this.certificateRepository = certificateRepository;
        this.rcepRuleRepository = rcepRuleRepository;
    }

    @Transactional
    public RcepOriginCertificate submitCertificate(RcepOriginCertificate certificate) {
        return certificateRepository.save(certificate);
    }

    @Transactional
    public OriginVerificationResult verifyCertificate(UUID certificateId) {
        RcepOriginCertificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new BusinessException("Certificate not found: " + certificateId));

        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        validateCertificateBasics(cert, errors);
        validateOriginCriterion(cert, errors, warnings);
        validateRvcIfApplicable(cert, errors, warnings);
        validateAgainstRcepRules(cert, errors, warnings);

        boolean passed = errors.isEmpty();
        String status = passed ? "VERIFIED" : "FAILED";

        cert.setVerificationStatus(status);
        cert.setVerificationNotes(buildNotes(errors, warnings));
        cert.setVerifiedAt(LocalDateTime.now());
        certificateRepository.save(cert);

        return OriginVerificationResult.builder()
                .certificateId(certificateId)
                .passed(passed)
                .errors(errors)
                .warnings(warnings)
                .rvcPercentage(cert.getRvcPercentage())
                .rvcMethod(cert.getRvcMethod())
                .originCriterion(cert.getOriginCriterion())
                .build();
    }

    public BigDecimal calculateRvcBuildDown(BigDecimal fobValue, BigDecimal nonOriginatingValue) {
        if (fobValue == null || fobValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("FOB value must be positive for RVC calculation");
        }
        return fobValue.subtract(nonOriginatingValue)
                .divide(fobValue, 4, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateRvcBuildUp(BigDecimal fobValue, BigDecimal originatingMaterialsValue) {
        if (fobValue == null || fobValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("FOB value must be positive for RVC calculation");
        }
        return originatingMaterialsValue
                .divide(fobValue, 4, RoundingMode.HALF_UP);
    }

    @Transactional
    public RcepOriginCertificate calculateAndSetRvc(UUID certificateId, String method,
                                                     BigDecimal fobValue,
                                                     BigDecimal nonOriginatingOrOriginatingValue) {
        RcepOriginCertificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new BusinessException("Certificate not found: " + certificateId));

        BigDecimal rvcPercentage;
        if ("BUILD_DOWN".equalsIgnoreCase(method)) {
            rvcPercentage = calculateRvcBuildDown(fobValue, nonOriginatingOrOriginatingValue);
            cert.setNonOriginatingValue(nonOriginatingOrOriginatingValue);
        } else if ("BUILD_UP".equalsIgnoreCase(method)) {
            rvcPercentage = calculateRvcBuildUp(fobValue, nonOriginatingOrOriginatingValue);
        } else {
            throw new BusinessException("Invalid RVC method: " + method + ". Use BUILD_DOWN or BUILD_UP");
        }

        cert.setFobValue(fobValue);
        cert.setRvcPercentage(rvcPercentage);
        cert.setRvcMethod(method);
        return certificateRepository.save(cert);
    }

    private void validateCertificateBasics(RcepOriginCertificate cert, List<String> errors) {
        if (cert.getCertificateNo() == null || cert.getCertificateNo().isBlank()) {
            errors.add("证书编号不能为空");
        }
        if (cert.getIssueDate() == null) {
            errors.add("签发日期不能为空");
        } else if (cert.getIssueDate().isAfter(LocalDate.now())) {
            errors.add("签发日期不能晚于当前日期");
        }
        if (cert.getExpiryDate() != null && cert.getExpiryDate().isBefore(LocalDate.now())) {
            errors.add("原产地证书已过期（过期日: " + cert.getExpiryDate() + "）");
        }
        if (cert.getIssuingCountry() == null || cert.getIssuingCountry().isBlank()) {
            errors.add("签发国不能为空");
        }
    }

    private void validateOriginCriterion(RcepOriginCertificate cert, List<String> errors, List<String> warnings) {
        String criterion = cert.getOriginCriterion();
        if (criterion == null || criterion.isBlank()) {
            errors.add("原产地标准不能为空");
            return;
        }

        List<String> validCriteria = List.of("WO", "PE", "RVC", "CTC", "CC", "CTH", "CTSH", "CR", "ACU");
        if (!validCriteria.contains(criterion.toUpperCase())) {
            warnings.add("原产地标准 '" + criterion + "' 非标准RCEP原产地标准代码");
        }
    }

    private void validateRvcIfApplicable(RcepOriginCertificate cert, List<String> errors, List<String> warnings) {
        String criterion = cert.getOriginCriterion();
        if (criterion == null) return;

        boolean needsRvc = criterion.equalsIgnoreCase("RVC") || criterion.equalsIgnoreCase("CR");
        if (!needsRvc) return;

        if (cert.getRvcPercentage() == null) {
            errors.add("使用RVC标准时必须提供区域价值成分百分比");
            return;
        }

        BigDecimal threshold = "BUILD_UP".equalsIgnoreCase(cert.getRvcMethod())
                ? RVC_BUILD_UP_THRESHOLD : RVC_BUILD_DOWN_THRESHOLD;

        if (cert.getRvcPercentage().compareTo(threshold) < 0) {
            errors.add(String.format("RVC百分比 %.2f%% 低于最低要求 %.2f%%（%s方法）",
                    cert.getRvcPercentage().multiply(new BigDecimal("100")),
                    threshold.multiply(new BigDecimal("100")),
                    cert.getRvcMethod() != null ? cert.getRvcMethod() : "BUILD_DOWN"));
        }

        if (cert.getFobValue() != null && cert.getNonOriginatingValue() != null) {
            BigDecimal recalculated = calculateRvcBuildDown(cert.getFobValue(), cert.getNonOriginatingValue());
            BigDecimal diff = recalculated.subtract(cert.getRvcPercentage()).abs();
            if (diff.compareTo(new BigDecimal("0.01")) > 0) {
                warnings.add(String.format("RVC重新计算值 %.2f%% 与申报值 %.2f%% 存在偏差",
                        recalculated.multiply(new BigDecimal("100")),
                        cert.getRvcPercentage().multiply(new BigDecimal("100"))));
            }
        }
    }

    private void validateAgainstRcepRules(RcepOriginCertificate cert, List<String> errors, List<String> warnings) {
        if (cert.getHsCode() == null || cert.getIssuingCountry() == null) return;

        List<RcepRule> rules = rcepRuleRepository.findApplicableRules(
                cert.getHsCode(), cert.getIssuingCountry(), "CN", LocalDate.now());

        if (rules.isEmpty()) {
            errors.add("未找到与 HS编码 " + cert.getHsCode() + " 及原产国 " + cert.getIssuingCountry() + " 匹配的RCEP规则");
        } else {
            RcepRule rule = rules.get(0);
            if (rule.getRuleOfOrigin() != null && !rule.getRuleOfOrigin().isBlank()) {
                String requiredCriterion = rule.getRuleOfOrigin();
                if (!requiredCriterion.toUpperCase().contains(cert.getOriginCriterion().toUpperCase())) {
                    warnings.add("RCEP规则要求原产地标准包含 '" + requiredCriterion +
                            "'，当前证书标准为 '" + cert.getOriginCriterion() + "'");
                }
            }
        }
    }

    private String buildNotes(List<String> errors, List<String> warnings) {
        StringBuilder sb = new StringBuilder();
        if (!errors.isEmpty()) {
            sb.append("错误: ").append(String.join("; ", errors));
        }
        if (!warnings.isEmpty()) {
            if (!sb.isEmpty()) sb.append(" | ");
            sb.append("警告: ").append(String.join("; ", warnings));
        }
        return sb.toString();
    }
}
