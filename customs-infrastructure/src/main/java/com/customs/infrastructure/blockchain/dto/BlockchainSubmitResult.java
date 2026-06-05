package com.customs.infrastructure.blockchain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockchainSubmitResult {

    private String txHash;
    private boolean success;
    private String errorMessage;
}
