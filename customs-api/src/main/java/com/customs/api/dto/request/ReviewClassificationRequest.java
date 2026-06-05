package com.customs.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ReviewClassificationRequest {

    @NotNull
    private String action;

    private String selectedHsCode;
}
