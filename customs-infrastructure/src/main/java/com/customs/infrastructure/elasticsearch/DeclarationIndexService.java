package com.customs.infrastructure.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.customs.common.dto.PageResult;
import com.customs.common.util.TenantContext;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.entity.DeclarationGoods;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DeclarationIndexService {

    private static final String INDEX_NAME = "declarations_v1";
    private final ElasticsearchClient esClient;

    public DeclarationIndexService(ElasticsearchClient esClient) {
        this.esClient = esClient;
    }

    public void indexDeclaration(Declaration declaration) {
        try {
            DeclarationESDocument doc = mapToDocument(declaration);
            esClient.index(i -> i
                    .index(INDEX_NAME)
                    .id(declaration.getId().toString())
                    .document(doc)
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to index declaration: " + declaration.getId(), e);
        }
    }

    public void deleteDeclaration(String declarationId) {
        try {
            esClient.delete(d -> d.index(INDEX_NAME).id(declarationId));
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete declaration from index: " + declarationId, e);
        }
    }

    public PageResult<DeclarationESDocument> search(String keyword, String status,
                                                     String dateFrom, String dateTo,
                                                     int page, int size) {
        String tenantId = TenantContext.getTenantId();
        try {
            SearchResponse<DeclarationESDocument> response = esClient.search(s -> s
                    .index(INDEX_NAME)
                    .query(q -> q.bool(b -> {
                        b.filter(f -> f.term(t -> t.field("tenantId").value(tenantId)));

                        if (status != null && !status.isBlank()) {
                            b.filter(f -> f.term(t -> t.field("status").value(status)));
                        }
                        if (keyword != null && !keyword.isBlank()) {
                            b.must(m -> m.multiMatch(mm -> mm
                                    .query(keyword)
                                    .fields("declarationNo^3", "consigneeName", "goods.itemName", "goods.hsCode")
                            ));
                        }
                        if (dateFrom != null && dateTo != null) {
                            b.filter(f -> f.range(r -> r
                                    .field("declareDate")
                                    .gte(JsonData.of(dateFrom))
                                    .lte(JsonData.of(dateTo))
                            ));
                        }
                        return b;
                    }))
                    .from(page * size)
                    .size(size)
                    .sort(so -> so.field(f -> f.field("createdAt").order(SortOrder.Desc))),
                    DeclarationESDocument.class
            );

            List<DeclarationESDocument> results = response.hits().hits().stream()
                    .map(Hit::source)
                    .collect(Collectors.toList());
            long total = response.hits().total() != null ? response.hits().total().value() : 0;

            return PageResult.of(results, page, size, total);
        } catch (IOException e) {
            throw new RuntimeException("Search failed", e);
        }
    }

    public Map<String, Long> getStatusAggregation() {
        String tenantId = TenantContext.getTenantId();
        try {
            SearchResponse<Void> response = esClient.search(s -> s
                    .index(INDEX_NAME)
                    .size(0)
                    .query(q -> q.term(t -> t.field("tenantId").value(tenantId)))
                    .aggregations("status_agg", a -> a.terms(t -> t.field("status"))),
                    Void.class
            );
            return response.aggregations().get("status_agg").sterms().buckets().array().stream()
                    .collect(Collectors.toMap(b -> b.key().stringValue(), b -> b.docCount()));
        } catch (IOException e) {
            throw new RuntimeException("Aggregation failed", e);
        }
    }

    private DeclarationESDocument mapToDocument(Declaration decl) {
        List<DeclarationESDocument.GoodsDoc> goodsDocs = decl.getGoodsList().stream()
                .map(g -> DeclarationESDocument.GoodsDoc.builder()
                        .goodsNo(g.getGoodsNo())
                        .itemName(g.getItemName())
                        .itemNameEn(g.getItemNameEn())
                        .hsCode(g.getHsCode())
                        .sku(g.getSku())
                        .quantity(g.getQuantity())
                        .unitPrice(g.getUnitPrice())
                        .totalPrice(g.getTotalPrice())
                        .originCountry(g.getOriginCountry())
                        .dutyAmount(g.getDutyAmount())
                        .build())
                .toList();

        return DeclarationESDocument.builder()
                .id(decl.getId().toString())
                .tenantId(TenantContext.getTenantId())
                .declarationNo(decl.getDeclarationNo())
                .status(decl.getStatus().name())
                .customsCode(decl.getCustomsCode())
                .portCode(decl.getPortCode())
                .ieFlag(decl.getIeFlag())
                .tradeMode(decl.getTradeMode())
                .consigneeName(decl.getConsigneeName())
                .agentName(decl.getAgentName())
                .declareDate(decl.getDeclareDate())
                .totalValue(decl.getTotalValue())
                .currency(decl.getCurrency())
                .totalWeightGross(decl.getTotalWeightGross())
                .submittedAt(decl.getSubmittedAt())
                .releasedAt(decl.getReleasedAt())
                .createdAt(decl.getCreatedAt())
                .createdBy(decl.getCreatedBy() != null ? decl.getCreatedBy().toString() : null)
                .goods(goodsDocs)
                .build();
    }
}
