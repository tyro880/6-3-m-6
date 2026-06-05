package com.customs.api.controller;

import com.customs.common.dto.ApiResponse;
import com.customs.common.dto.PageResult;
import com.customs.infrastructure.elasticsearch.DeclarationESDocument;
import com.customs.infrastructure.elasticsearch.DeclarationIndexService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final DeclarationIndexService indexService;

    public SearchController(DeclarationIndexService indexService) {
        this.indexService = indexService;
    }

    @PostMapping("/declarations")
    public ApiResponse<PageResult<DeclarationESDocument>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResult<DeclarationESDocument> result = indexService.search(keyword, status, dateFrom, dateTo, page, size);
        return ApiResponse.success(result);
    }

    @GetMapping("/declarations/aggregations")
    public ApiResponse<Map<String, Long>> aggregations() {
        return ApiResponse.success(indexService.getStatusAggregation());
    }
}
