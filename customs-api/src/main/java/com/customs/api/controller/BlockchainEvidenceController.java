package com.customs.api.controller;

import com.customs.api.dto.response.BlockchainEvidenceResponse;
import com.customs.application.blockchain.BlockchainEvidenceService;
import com.customs.application.blockchain.BlockchainEvidenceStats;
import com.customs.common.dto.ApiResponse;
import com.customs.domain.blockchain.entity.BlockchainEvidence;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/blockchain")
public class BlockchainEvidenceController {

    private final BlockchainEvidenceService blockchainEvidenceService;

    public BlockchainEvidenceController(BlockchainEvidenceService blockchainEvidenceService) {
        this.blockchainEvidenceService = blockchainEvidenceService;
    }

    @GetMapping("/evidence/{declarationId}")
    public ApiResponse<List<BlockchainEvidenceResponse>> getEvidenceChain(@PathVariable UUID declarationId) {
        List<BlockchainEvidence> evidences = blockchainEvidenceService.getEvidenceChain(declarationId);
        List<BlockchainEvidenceResponse> responses = evidences.stream()
                .map(BlockchainEvidenceResponse::from)
                .toList();
        return ApiResponse.success(responses);
    }

    @PostMapping("/verify/{evidenceId}")
    public ApiResponse<Map<String, Object>> verifyEvidence(@PathVariable UUID evidenceId) {
        boolean verified = blockchainEvidenceService.verifyEvidence(evidenceId);
        return ApiResponse.success(Map.of(
                "evidenceId", evidenceId.toString(),
                "verified", verified
        ));
    }

    @PostMapping("/recheck/{evidenceId}")
    public ApiResponse<BlockchainEvidenceResponse> recheckStatus(@PathVariable UUID evidenceId) {
        BlockchainEvidence evidence = blockchainEvidenceService.recheckEvidenceStatus(evidenceId);
        if (evidence == null) {
            return ApiResponse.error(404, "Evidence not found: " + evidenceId);
        }
        return ApiResponse.success(BlockchainEvidenceResponse.from(evidence));
    }

    @PostMapping("/callback")
    public ApiResponse<Void> handleChainCallback(@RequestBody Map<String, Object> payload) {
        String txHash = (String) payload.get("txHash");
        int status = payload.get("status") != null ? ((Number) payload.get("status")).intValue() : 0;
        long blockNumber = payload.get("blockNumber") != null ? ((Number) payload.get("blockNumber")).longValue() : 0;
        long timestamp = payload.get("timestamp") != null ? ((Number) payload.get("timestamp")).longValue() : System.currentTimeMillis();

        blockchainEvidenceService.handleStatusCallback(txHash, status, blockNumber, timestamp);
        return ApiResponse.success();
    }

    @PostMapping("/retry-all")
    public ApiResponse<Void> triggerRetry() {
        blockchainEvidenceService.retryFailedEvidences();
        return ApiResponse.success();
    }

    @GetMapping("/stats")
    public ApiResponse<BlockchainEvidenceStats> getStats() {
        BlockchainEvidenceStats stats = blockchainEvidenceService.getStats();
        return ApiResponse.success(stats);
    }
}
