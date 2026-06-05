package com.customs.api.dto.request;

import lombok.Data;

import java.util.UUID;

@Data
public class ClassifyHsRequest {

    private UUID goodsId;
    private String description;
    private String descriptionEn;
    private String categoryHint;
}
