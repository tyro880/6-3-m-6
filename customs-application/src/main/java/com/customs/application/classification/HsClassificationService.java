package com.customs.application.classification;

import com.customs.common.enums.ReviewStatus;
import com.customs.common.exception.BusinessException;
import com.customs.domain.classification.entity.HsClassificationResult;
import com.customs.domain.classification.repository.HsClassificationResultRepository;
import com.customs.domain.declaration.entity.DeclarationGoods;
import com.customs.domain.declaration.repository.DeclarationGoodsRepository;
import com.customs.infrastructure.classification.HsClassificationClient;
import com.customs.infrastructure.classification.dto.HsClassificationRemoteResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class HsClassificationService {

    private final HsClassificationClient classificationClient;
    private final HsClassificationResultRepository classificationResultRepository;
    private final DeclarationGoodsRepository declarationGoodsRepository;
    private final ObjectMapper objectMapper;

    public HsClassificationService(HsClassificationClient classificationClient,
                                   HsClassificationResultRepository classificationResultRepository,
                                   DeclarationGoodsRepository declarationGoodsRepository,
                                   ObjectMapper objectMapper) {
        this.classificationClient = classificationClient;
        this.classificationResultRepository = classificationResultRepository;
        this.declarationGoodsRepository = declarationGoodsRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public HsClassificationResult classify(UUID goodsId, String descriptionOverride,
                                           String descriptionEn, String categoryHint) {
        DeclarationGoods goods = declarationGoodsRepository.findById(goodsId)
                .orElseThrow(() -> new BusinessException("Declaration goods not found: " + goodsId));

        String description = descriptionOverride != null && !descriptionOverride.isBlank()
                ? descriptionOverride : goods.getItemName();
        String enDesc = descriptionEn != null ? descriptionEn : goods.getItemNameEn();

        HsClassificationRemoteResponse response = classificationClient.classify(description, enDesc, categoryHint);

        String candidatesJson;
        try {
            candidatesJson = objectMapper.writeValueAsString(response.getCandidates());
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize candidates", e);
        }

        HsClassificationResult result = HsClassificationResult.builder()
                .declarationGoodsId(goodsId)
                .requestDescription(description)
                .requestDescriptionEn(enDesc)
                .categoryHint(categoryHint)
                .reviewStatus(ReviewStatus.PENDING)
                .modelVersion(response.getModelVersion())
                .candidates(candidatesJson)
                .build();

        return classificationResultRepository.save(result);
    }

    @Transactional
    public HsClassificationResult approve(UUID classificationId, String selectedHsCode, UUID reviewerId) {
        HsClassificationResult result = classificationResultRepository.findById(classificationId)
                .orElseThrow(() -> new BusinessException("Classification result not found: " + classificationId));

        if (result.getReviewStatus() != ReviewStatus.PENDING) {
            throw new BusinessException("Classification result already reviewed");
        }

        result.setReviewStatus(ReviewStatus.APPROVED);
        result.setSelectedHsCode(selectedHsCode);
        result.setReviewedBy(reviewerId);
        result.setReviewedAt(LocalDateTime.now());

        if (result.getDeclarationGoodsId() != null) {
            DeclarationGoods goods = declarationGoodsRepository.findById(result.getDeclarationGoodsId()).orElse(null);
            if (goods != null) {
                goods.setHsCode(selectedHsCode);
                declarationGoodsRepository.save(goods);
            }
        }

        return classificationResultRepository.save(result);
    }

    @Transactional
    public HsClassificationResult reject(UUID classificationId, UUID reviewerId) {
        HsClassificationResult result = classificationResultRepository.findById(classificationId)
                .orElseThrow(() -> new BusinessException("Classification result not found: " + classificationId));

        if (result.getReviewStatus() != ReviewStatus.PENDING) {
            throw new BusinessException("Classification result already reviewed");
        }

        result.setReviewStatus(ReviewStatus.REJECTED);
        result.setReviewedBy(reviewerId);
        result.setReviewedAt(LocalDateTime.now());

        return classificationResultRepository.save(result);
    }

    public Page<HsClassificationResult> listPending(Pageable pageable) {
        return classificationResultRepository.findByReviewStatus(ReviewStatus.PENDING, pageable);
    }

    public HsClassificationResult getResult(UUID id) {
        return classificationResultRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Classification result not found: " + id));
    }
}
