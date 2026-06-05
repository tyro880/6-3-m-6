package com.customs.infrastructure.tax;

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
public class ExchangeRateClient {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateClient.class);
    private static final String CACHE_PREFIX = "exchange_rate:";

    private final RestTemplate restTemplate;
    private final StringRedisTemplate redisTemplate;

    @Value("${customs.exchange-rate.url:https://api.exchangerate-api.com/v4/latest/}")
    private String baseUrl;

    @Value("${customs.exchange-rate.cache-ttl-hours:4}")
    private int cacheTtlHours;

    public ExchangeRateClient(StringRedisTemplate redisTemplate) {
        this.restTemplate = new RestTemplate();
        this.redisTemplate = redisTemplate;
    }

    public BigDecimal getRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return BigDecimal.ONE;
        }

        String cacheKey = CACHE_PREFIX + fromCurrency + "_" + toCurrency;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return new BigDecimal(cached);
        }

        try {
            String url = baseUrl + fromCurrency;
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("rates")) {
                @SuppressWarnings("unchecked")
                Map<String, Number> rates = (Map<String, Number>) response.get("rates");
                Number rate = rates.get(toCurrency.toUpperCase());
                if (rate != null) {
                    BigDecimal result = new BigDecimal(rate.toString());
                    redisTemplate.opsForValue().set(cacheKey, result.toPlainString(),
                            Duration.ofHours(cacheTtlHours));
                    return result;
                }
            }
            throw new RuntimeException("Exchange rate not found for " + fromCurrency + " -> " + toCurrency);
        } catch (Exception e) {
            log.error("Failed to fetch exchange rate {}->{}, checking fallback", fromCurrency, toCurrency, e);
            String fallbackKey = CACHE_PREFIX + "fallback:" + fromCurrency + "_" + toCurrency;
            String fallback = redisTemplate.opsForValue().get(fallbackKey);
            if (fallback != null) {
                return new BigDecimal(fallback);
            }
            throw new RuntimeException("Exchange rate unavailable for " + fromCurrency + " -> " + toCurrency, e);
        }
    }
}
