package com.customs.infrastructure.blockchain;

import com.customs.common.enums.EvidenceEventType;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.entity.DeclarationGoods;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EvidenceHashGenerator {

    private final ObjectMapper objectMapper;

    public EvidenceHashGenerator() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);
        this.objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    }

    public String generateHash(Declaration declaration, EvidenceEventType eventType) {
        String snapshot = generateSnapshot(declaration, eventType);
        return sha256(snapshot);
    }

    public String generateSnapshot(Declaration declaration, EvidenceEventType eventType) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("declarationNo", declaration.getDeclarationNo());
        data.put("eventType", eventType.name());
        data.put("status", declaration.getStatus().name());
        data.put("consigneeCode", declaration.getConsigneeCode());
        data.put("consigneeName", declaration.getConsigneeName());
        data.put("customsCode", declaration.getCustomsCode());
        data.put("ieFlag", declaration.getIeFlag());
        data.put("totalValue", declaration.getTotalValue());
        data.put("currency", declaration.getCurrency());
        data.put("totalDuty", declaration.getTotalDuty());
        data.put("totalTax", declaration.getTotalTax());
        data.put("totalWeightGross", declaration.getTotalWeightGross());
        data.put("totalPackages", declaration.getTotalPackages());
        data.put("declareDate", declaration.getDeclareDate());
        data.put("submittedAt", declaration.getSubmittedAt());
        data.put("acceptedAt", declaration.getAcceptedAt());
        data.put("releasedAt", declaration.getReleasedAt());

        List<Map<String, Object>> goodsData = declaration.getGoodsList().stream()
                .map(this::serializeGoods)
                .toList();
        data.put("goodsList", goodsData);
        data.put("timestamp", System.currentTimeMillis());

        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize declaration snapshot", e);
        }
    }

    private Map<String, Object> serializeGoods(DeclarationGoods goods) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("goodsNo", goods.getGoodsNo());
        map.put("itemName", goods.getItemName());
        map.put("hsCode", goods.getHsCode());
        map.put("quantity", goods.getQuantity());
        map.put("unitPrice", goods.getUnitPrice());
        map.put("totalPrice", goods.getTotalPrice());
        map.put("originCountry", goods.getOriginCountry());
        map.put("dutyRate", goods.getDutyRate());
        map.put("dutyAmount", goods.getDutyAmount());
        return map;
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder("0x");
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
}
