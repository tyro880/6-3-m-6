package com.customs.infrastructure.blockchain;

import com.customs.infrastructure.blockchain.dto.BlockchainSubmitResult;
import com.customs.infrastructure.blockchain.dto.BlockchainTxReceipt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BlockchainClient {

    private static final Logger log = LoggerFactory.getLogger(BlockchainClient.class);

    private final RestTemplate restTemplate;

    @Value("${customs.blockchain.node-url:http://localhost:8545}")
    private String nodeUrl;

    @Value("${customs.blockchain.contract-address:}")
    private String contractAddress;

    @Value("${customs.blockchain.private-key:}")
    private String privateKey;

    @Value("${customs.blockchain.group-id:1}")
    private int groupId;

    @Value("${customs.blockchain.enabled:false}")
    private boolean enabled;

    public BlockchainClient() {
        this.restTemplate = new RestTemplate();
    }

    public boolean isEnabled() {
        return enabled && contractAddress != null && !contractAddress.isBlank();
    }

    public BlockchainSubmitResult submitEvidence(String dataHash, String eventType, String declarationId) {
        if (!isEnabled()) {
            log.warn("Blockchain is disabled, skipping evidence submission for declaration {}", declarationId);
            return BlockchainSubmitResult.builder()
                    .success(false)
                    .errorMessage("Blockchain is disabled")
                    .build();
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("groupId", groupId);
            params.put("contractAddress", contractAddress);
            params.put("funcName", "storeEvidence");
            params.put("funcParam", List.of(declarationId, eventType, dataHash, String.valueOf(System.currentTimeMillis())));
            params.put("userAddress", privateKey);

            Map<String, Object> rpcRequest = new HashMap<>();
            rpcRequest.put("jsonrpc", "2.0");
            rpcRequest.put("method", "sendTransaction");
            rpcRequest.put("params", List.of(params));
            rpcRequest.put("id", 1);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(rpcRequest, headers);

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(nodeUrl, entity, Map.class);

            if (response != null && response.containsKey("result")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> result = (Map<String, Object>) response.get("result");
                String txHash = (String) result.get("transactionHash");
                return BlockchainSubmitResult.builder()
                        .txHash(txHash)
                        .success(true)
                        .build();
            }

            String error = response != null ? response.toString() : "null response";
            log.error("Blockchain submission failed: {}", error);
            return BlockchainSubmitResult.builder()
                    .success(false)
                    .errorMessage("RPC error: " + error)
                    .build();

        } catch (Exception e) {
            log.error("Blockchain submission exception for declaration {}", declarationId, e);
            return BlockchainSubmitResult.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    public BlockchainTxReceipt getTransactionReceipt(String txHash) {
        if (!isEnabled()) return null;

        try {
            Map<String, Object> rpcRequest = new HashMap<>();
            rpcRequest.put("jsonrpc", "2.0");
            rpcRequest.put("method", "getTransactionReceipt");
            rpcRequest.put("params", List.of(txHash));
            rpcRequest.put("id", 1);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(rpcRequest, headers);

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(nodeUrl, entity, Map.class);

            if (response != null && response.containsKey("result")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> result = (Map<String, Object>) response.get("result");
                if (result != null) {
                    return BlockchainTxReceipt.builder()
                            .txHash(txHash)
                            .blockNumber(Long.parseLong(result.getOrDefault("blockNumber", "0").toString()))
                            .timestamp(System.currentTimeMillis())
                            .status(Integer.parseInt(result.getOrDefault("status", "0").toString()))
                            .contractAddress(contractAddress)
                            .build();
                }
            }
        } catch (Exception e) {
            log.error("Failed to get transaction receipt for {}", txHash, e);
        }
        return null;
    }

    public boolean verifyEvidence(String txHash, String expectedHash) {
        BlockchainTxReceipt receipt = getTransactionReceipt(txHash);
        return receipt != null && receipt.getStatus() == 1;
    }
}
