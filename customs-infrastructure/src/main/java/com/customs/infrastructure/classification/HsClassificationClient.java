package com.customs.infrastructure.classification;

import com.customs.infrastructure.classification.dto.HsClassificationRemoteResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class HsClassificationClient {

    private static final Logger log = LoggerFactory.getLogger(HsClassificationClient.class);

    private final RestTemplate restTemplate;

    @Value("${customs.hs-classification.url:http://localhost:8000}")
    private String classificationUrl;

    public HsClassificationClient() {
        this.restTemplate = new RestTemplate();
    }

    public HsClassificationRemoteResponse classify(String description, String descriptionEn, String categoryHint) {
        try {
            String url = classificationUrl + "/api/classify";

            Map<String, String> body = new HashMap<>();
            body.put("description", description);
            if (descriptionEn != null && !descriptionEn.isBlank()) {
                body.put("description_en", descriptionEn);
            }
            if (categoryHint != null && !categoryHint.isBlank()) {
                body.put("category_hint", categoryHint);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

            HsClassificationRemoteResponse response = restTemplate.postForObject(
                    url, entity, HsClassificationRemoteResponse.class);

            if (response == null) {
                throw new RuntimeException("Null response from classification service");
            }

            return response;
        } catch (Exception e) {
            log.error("HS classification service call failed for description: {}", description, e);
            throw new RuntimeException("HS classification service unavailable: " + e.getMessage(), e);
        }
    }
}
