package com.customs.api.controller;

import com.customs.api.dto.request.CreateDeclarationRequest;
import com.customs.api.dto.request.DeclarationEventRequest;
import com.customs.api.dto.response.DeclarationResponse;
import com.customs.application.declaration.DeclarationApplicationService;
import com.customs.common.dto.ApiResponse;
import com.customs.common.dto.PageResult;
import com.customs.common.enums.DeclarationEvent;
import com.customs.domain.declaration.entity.Declaration;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/declarations")
public class DeclarationController {

    private final DeclarationApplicationService declarationService;

    public DeclarationController(DeclarationApplicationService declarationService) {
        this.declarationService = declarationService;
    }

    @PostMapping
    public ApiResponse<DeclarationResponse> create(@Valid @RequestBody CreateDeclarationRequest request,
                                                    Authentication auth) {
        UUID userId = UUID.fromString(auth.getPrincipal().toString());
        Declaration declaration = request.toEntity();
        Declaration created = declarationService.createDeclaration(declaration, userId);
        return ApiResponse.success(DeclarationResponse.from(created));
    }

    @GetMapping
    public ApiResponse<PageResult<DeclarationResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Declaration> result = declarationService.listDeclarations(PageRequest.of(page, size));
        PageResult<DeclarationResponse> pageResult = PageResult.of(
                result.getContent().stream().map(DeclarationResponse::from).toList(),
                page, size, result.getTotalElements()
        );
        return ApiResponse.success(pageResult);
    }

    @GetMapping("/{id}")
    public ApiResponse<DeclarationResponse> get(@PathVariable UUID id) {
        Declaration declaration = declarationService.getDeclaration(id);
        return ApiResponse.success(DeclarationResponse.from(declaration));
    }

    @PutMapping("/{id}")
    public ApiResponse<DeclarationResponse> update(@PathVariable UUID id,
                                                    @Valid @RequestBody CreateDeclarationRequest request) {
        Declaration updated = declarationService.updateDeclaration(id, request.toEntity());
        return ApiResponse.success(DeclarationResponse.from(updated));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        declarationService.deleteDeclaration(id);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<Void> submit(@PathVariable UUID id) {
        declarationService.submitDeclaration(id);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/event")
    public ApiResponse<Boolean> sendEvent(@PathVariable UUID id,
                                           @Valid @RequestBody DeclarationEventRequest request) {
        boolean result = declarationService.processEvent(id, request.getEvent());
        return ApiResponse.success(result);
    }
}
