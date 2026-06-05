package com.customs.infrastructure.customs;

import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.entity.DeclarationGoods;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class CEB311Generator {

    private final Configuration freemarkerConfig;

    public CEB311Generator() {
        this.freemarkerConfig = new Configuration(Configuration.VERSION_2_3_32);
        this.freemarkerConfig.setClassForTemplateLoading(getClass(), "/templates/");
        this.freemarkerConfig.setDefaultEncoding("UTF-8");
    }

    public String generate(Declaration declaration) {
        try {
            Template template = freemarkerConfig.getTemplate("ceb311.ftl");
            Map<String, Object> model = buildModel(declaration);
            StringWriter writer = new StringWriter();
            template.process(model, writer);
            return writer.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate CEB311 XML", e);
        }
    }

    private Map<String, Object> buildModel(Declaration declaration) {
        Map<String, Object> model = new HashMap<>();
        String guid = UUID.randomUUID().toString().replace("-", "").toUpperCase();

        Map<String, Object> message = new HashMap<>();
        message.put("guid", guid);
        message.put("version", "1.0");
        model.put("message", message);

        Map<String, Object> head = new HashMap<>();
        head.put("guid", guid);
        head.put("appType", "1");
        head.put("appTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        head.put("appStatus", "2");
        head.put("orderNo", declaration.getDeclarationNo());
        head.put("ebpCode", declaration.getAgentCode());
        head.put("ebpName", declaration.getAgentName());
        head.put("ebcCode", declaration.getConsigneeCode());
        head.put("ebcName", declaration.getConsigneeName());
        head.put("customsCode", declaration.getCustomsCode());
        head.put("portCode", declaration.getPortCode());
        head.put("ieFlag", declaration.getIeFlag());
        head.put("totalValue", declaration.getTotalValue());
        head.put("currency", declaration.getCurrency());
        head.put("totalWeight", declaration.getTotalWeightGross());
        head.put("totalPackages", declaration.getTotalPackages());
        model.put("head", head);

        List<Map<String, Object>> goodsList = new ArrayList<>();
        for (DeclarationGoods g : declaration.getGoodsList()) {
            Map<String, Object> goods = new HashMap<>();
            goods.put("gnum", g.getGoodsNo());
            goods.put("itemNo", g.getSku() != null ? g.getSku() : "");
            goods.put("itemName", g.getItemName());
            goods.put("gmodel", g.getSpecification() != null ? g.getSpecification() : "");
            goods.put("itemDescribe", g.getItemNameEn() != null ? g.getItemNameEn() : "");
            goods.put("hscode", g.getHsCode());
            goods.put("barCode", "");
            goods.put("unit", g.getUnit());
            goods.put("qty", g.getQuantity());
            goods.put("price", g.getUnitPrice());
            goods.put("totalPrice", g.getTotalPrice());
            goods.put("currency", g.getCurrency() != null ? g.getCurrency() : "142");
            goods.put("country", g.getOriginCountry() != null ? g.getOriginCountry() : "");
            goodsList.add(goods);
        }
        model.put("goods", goodsList);

        Map<String, Object> transfer = new HashMap<>();
        transfer.put("copCode", declaration.getAgentCode());
        transfer.put("copName", declaration.getAgentName());
        transfer.put("dxpId", declaration.getAgentCode());
        model.put("transfer", transfer);

        return model;
    }
}
