package com.customs.api.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class TaxCalculationRequest {

    private UUID goodsId;
    private UUID declarationId;
}
