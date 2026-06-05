package com.customs.infrastructure.classification.dto;

import lombok.Data;

import java.util.List;

@Data
public class HsClassificationRemoteResponse {

    private List<HsCandidate> candidates;
    private String modelVersion;
    private int processingTimeMs;

    @Data
    public static class HsCandidate {
        private String hsCode;
        private String hsDescription;
        private double confidence;
    }
}
