package com.customs.infrastructure.customs;

import com.customs.common.exception.CustomsSubmissionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class SingleWindowClient {

    @Value("${customs.singlewindow.sandbox-url:https://ceb2.chinaport.gov.cn/ceb2grab/}")
    private String singleWindowUrl;

    private final RestTemplate restTemplate;

    public SingleWindowClient() {
        this.restTemplate = new RestTemplate();
    }

    public String submit(String signedXml, String messageType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_XML);
        headers.set("MessageType", messageType);

        HttpEntity<String> request = new HttpEntity<>(signedXml, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    singleWindowUrl + "receive",
                    HttpMethod.POST,
                    request,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Successfully submitted {} to Single Window", messageType);
                return response.getBody();
            }
            throw new CustomsSubmissionException("Submission failed with status: " + response.getStatusCode());
        } catch (CustomsSubmissionException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to submit to Single Window", e);
            throw new CustomsSubmissionException("Submission failed: " + e.getMessage());
        }
    }
}
