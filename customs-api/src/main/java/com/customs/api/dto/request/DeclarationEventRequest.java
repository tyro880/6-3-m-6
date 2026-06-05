package com.customs.api.dto.request;

import com.customs.common.enums.DeclarationEvent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeclarationEventRequest {

    @NotNull(message = "Event is required")
    private DeclarationEvent event;
}
