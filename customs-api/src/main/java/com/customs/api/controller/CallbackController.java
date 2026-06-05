package com.customs.api.controller;

import com.customs.common.dto.ApiResponse;
import com.customs.common.enums.DeclarationEvent;
import com.customs.application.statemachine.DeclarationStateMachineService;
import com.customs.domain.declaration.repository.DeclarationRepository;
import com.customs.infrastructure.customs.CallbackSignatureVerifier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/customs/callback")
public class CallbackController {

    private final DeclarationStateMachineService stateMachineService;
    private final DeclarationRepository declarationRepository;
    private final CallbackSignatureVerifier signatureVerifier;

    public CallbackController(DeclarationStateMachineService stateMachineService,
                              DeclarationRepository declarationRepository,
                              CallbackSignatureVerifier signatureVerifier) {
        this.stateMachineService = stateMachineService;
        this.declarationRepository = declarationRepository;
        this.signatureVerifier = signatureVerifier;
    }

    @PostMapping(consumes = MediaType.APPLICATION_XML_VALUE)
    public String handleCallback(@RequestBody String xmlBody) {
        log.info("Received customs callback");

        if (!signatureVerifier.verify(xmlBody)) {
            log.warn("Customs callback signature verification failed");
            return "<Response><Code>10403</Code><Message>Signature verification failed</Message></Response>";
        }

        String orderNo = extractXmlValue(xmlBody, "orderNo");
        String returnStatus = extractXmlValue(xmlBody, "returnStatus");

        if (orderNo == null || returnStatus == null) {
            return "<Response><Code>10001</Code><Message>Invalid callback data</Message></Response>";
        }

        var declaration = declarationRepository.findByDeclarationNo(orderNo);
        if (declaration.isEmpty()) {
            log.warn("Declaration not found for callback: {}", orderNo);
            return "<Response><Code>10002</Code><Message>Declaration not found</Message></Response>";
        }

        DeclarationEvent event = mapStatusToEvent(returnStatus);
        if (event != null) {
            stateMachineService.sendEvent(declaration.get().getId(), event);
        }

        return "<Response><Code>10000</Code><Message>OK</Message></Response>";
    }

    private DeclarationEvent mapStatusToEvent(String status) {
        return switch (status) {
            case "2" -> DeclarationEvent.ACCEPT;
            case "3" -> DeclarationEvent.REJECT;
            case "100" -> DeclarationEvent.RELEASE;
            case "120" -> DeclarationEvent.HOLD;
            case "800" -> DeclarationEvent.COMPLETE;
            default -> {
                log.warn("Unknown customs status code: {}", status);
                yield null;
            }
        };
    }

    private String extractXmlValue(String xml, String tag) {
        String openTag = "<ceb:" + tag + ">";
        String closeTag = "</ceb:" + tag + ">";
        int start = xml.indexOf(openTag);
        int end = xml.indexOf(closeTag);
        if (start == -1 || end == -1) {
            openTag = "<" + tag + ">";
            closeTag = "</" + tag + ">";
            start = xml.indexOf(openTag);
            end = xml.indexOf(closeTag);
        }
        if (start == -1 || end == -1) return null;
        return xml.substring(start + openTag.length(), end);
    }
}
