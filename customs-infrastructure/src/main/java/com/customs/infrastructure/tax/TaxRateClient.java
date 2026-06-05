package com.customs.infrastructure.tax;

import com.customs.infrastructure.tax.dto.TaxRateInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

@Service
public class TaxRateClient {

    private static final Logger log = LoggerFactory.getLogger(TaxRateClient.class);
    private static final String CACHE_PREFIX = "tax_rate:";

    private final RestTemplate restTemplate;
    private final StringRedisTemplate redisTemplate;

    @Value("${customs.tax-rate.url:}")
    private String taxRateApiUrl;

    @Value("${customs.tax-rate.api-key:}")
    private String apiKey;

    @Value("${customs.tax-rate.cache-ttl-hours:24}")
    private int cacheTtlHours;

    public TaxRateClient(StringRedisTemplate redisTemplate) {
        this.restTemplate = new RestTemplate();
        this.redisTemplate = redisTemplate;
    }

    public TaxRateInfo getTaxRate(String hsCode) {
        String cacheKey = CACHE_PREFIX + hsCode;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return TaxRateInfo.fromCacheString(cached);
        }

        if (taxRateApiUrl == null || taxRateApiUrl.isBlank()) {
            return getDefaultTaxRate(hsCode);
        }

        try {
            String url = taxRateApiUrl + "?hsCode=" + hsCode;
            if (apiKey != null && !apiKey.isBlank()) {
                url += "&apiKey=" + apiKey;
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null) {
                TaxRateInfo info = TaxRateInfo.builder()
                        .hsCode(hsCode)
                        .mfnRate(parseBigDecimal(response.get("mfnRate")))
                        .generalRate(parseBigDecimal(response.get("generalRate")))
                        .vatRate(parseBigDecimal(response.get("vatRate"), "0.13"))
                        .consumptionTaxRate(parseBigDecimal(response.get("consumptionTaxRate"), "0"))
                        .build();
                redisTemplate.opsForValue().set(cacheKey, info.toCacheString(),
                        Duration.ofHours(cacheTtlHours));
                return info;
            }
        } catch (Exception e) {
            log.error("Failed to fetch tax rate for HS code: {}", hsCode, e);
        }

        return getDefaultTaxRate(hsCode);
    }

    private TaxRateInfo getDefaultTaxRate(String hsCode) {
        return TaxRateInfo.builder()
                .hsCode(hsCode)
                .mfnRate(new BigDecimal("0.08"))
                .generalRate(new BigDecimal("0.20"))
                .vatRate(new BigDecimal("0.13"))
                .consumptionTaxRate(BigDecimal.ZERO)
                .build();
    }

    private BigDecimal parseBigDecimal(Object value) {
        return parseBigDecimal(value, "0");
    }

    private BigDecimal parseBigDecimal(Object value, String defaultValue) {
        if (value == null) return new BigDecimal(defaultValue);
        return new BigDecimal(value.toString());
    }
}
