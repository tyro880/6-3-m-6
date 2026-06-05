package com.customs.infrastructure.blockchain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockchainTxReceipt {

    private String txHash;
    private long blockNumber;
    private long timestamp;
    private int status;
    private String contractAddress;
}
