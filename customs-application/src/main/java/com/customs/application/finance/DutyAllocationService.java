package com.customs.application.finance;

import com.customs.common.enums.DutyAllocationType;
import com.customs.common.exception.BusinessException;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.entity.DeclarationGoods;
import com.customs.domain.declaration.repository.DeclarationRepository;
import com.customs.domain.finance.entity.DutyAllocation;
import com.customs.domain.finance.entity.DutyRecord;
import com.customs.domain.finance.repository.DutyRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DutyAllocationService {

    private final DutyRecordRepository dutyRecordRepository;
    private final DeclarationRepository declarationRepository;

    public DutyAllocationService(DutyRecordRepository dutyRecordRepository,
                                  DeclarationRepository declarationRepository) {
        this.dutyRecordRepository = dutyRecordRepository;
        this.declarationRepository = declarationRepository;
    }

    @Transactional
    public DutyRecord allocateDuties(UUID declarationId, DutyAllocationType allocationType) {
        Declaration declaration = declarationRepository.findByIdWithGoods(declarationId)
                .orElseThrow(() -> new BusinessException("Declaration not found"));

        if (declaration.getTotalDuty() == null || declaration.getTotalDuty().compareTo(BigDecimal.ZERO) == 0) {
            throw new BusinessException("No duty amount to allocate");
        }

        List<DeclarationGoods> goodsList = declaration.getGoodsList();
        if (goodsList.isEmpty()) {
            throw new BusinessException("No goods to allocate duties to");
        }

        BigDecimal totalDuty = declaration.getTotalDuty();
        BigDecimal totalTax = declaration.getTotalTax() != null ? declaration.getTotalTax() : BigDecimal.ZERO;

        DutyRecord record = dutyRecordRepository.findByDeclarationId(declarationId)
                .orElse(DutyRecord.builder()
                        .declarationId(declarationId)
                        .allocations(new ArrayList<>())
                        .build());

        record.setTotalDuty(totalDuty);
        record.setTotalTax(totalTax);
        record.setAllocationType(allocationType);
        record.setAllocated(true);
        record.setPaymentStatus("PENDING");
        record.getAllocations().clear();

        List<BigDecimal> ratios = calculateRatios(goodsList, allocationType);

        BigDecimal allocatedDutySum = BigDecimal.ZERO;
        BigDecimal allocatedTaxSum = BigDecimal.ZERO;

        for (int i = 0; i < goodsList.size(); i++) {
            DeclarationGoods goods = goodsList.get(i);
            BigDecimal ratio = ratios.get(i);

            BigDecimal dutyPart = totalDuty.multiply(ratio).setScale(4, RoundingMode.HALF_UP);
            BigDecimal taxPart = totalTax.multiply(ratio).setScale(4, RoundingMode.HALF_UP);

            allocatedDutySum = allocatedDutySum.add(dutyPart);
            allocatedTaxSum = allocatedTaxSum.add(taxPart);

            DutyAllocation allocation = DutyAllocation.builder()
                    .dutyRecord(record)
                    .goodsId(goods.getId())
                    .allocationRatio(ratio)
                    .allocatedDuty(dutyPart)
                    .allocatedTax(taxPart)
                    .build();

            record.getAllocations().add(allocation);

            goods.setDutyAmount(dutyPart);
            goods.setTaxAmount(taxPart);
        }

        // Tail difference correction: add rounding error to last item
        BigDecimal dutyDiff = totalDuty.subtract(allocatedDutySum);
        BigDecimal taxDiff = totalTax.subtract(allocatedTaxSum);

        if (dutyDiff.compareTo(BigDecimal.ZERO) != 0 || taxDiff.compareTo(BigDecimal.ZERO) != 0) {
            DutyAllocation lastAllocation = record.getAllocations().get(record.getAllocations().size() - 1);
            lastAllocation.setAllocatedDuty(lastAllocation.getAllocatedDuty().add(dutyDiff));
            lastAllocation.setAllocatedTax(lastAllocation.getAllocatedTax().add(taxDiff));

            DeclarationGoods lastGoods = goodsList.get(goodsList.size() - 1);
            lastGoods.setDutyAmount(lastGoods.getDutyAmount().add(dutyDiff));
            lastGoods.setTaxAmount(lastGoods.getTaxAmount().add(taxDiff));
        }

        declarationRepository.save(declaration);
        return dutyRecordRepository.save(record);
    }

    private List<BigDecimal> calculateRatios(List<DeclarationGoods> goodsList, DutyAllocationType type) {
        return switch (type) {
            case WEIGHT -> calculateByWeight(goodsList);
            case VALUE -> calculateByValue(goodsList);
            case CUSTOM -> calculateEqual(goodsList);
        };
    }

    private List<BigDecimal> calculateByWeight(List<DeclarationGoods> goodsList) {
        BigDecimal totalWeight = goodsList.stream()
                .map(g -> g.getWeightGross() != null ? g.getWeightGross() : BigDecimal.ONE)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) {
            return calculateEqual(goodsList);
        }

        return goodsList.stream()
                .map(g -> {
                    BigDecimal weight = g.getWeightGross() != null ? g.getWeightGross() : BigDecimal.ONE;
                    return weight.divide(totalWeight, 6, RoundingMode.HALF_UP);
                })
                .toList();
    }

    private List<BigDecimal> calculateByValue(List<DeclarationGoods> goodsList) {
        BigDecimal totalValue = goodsList.stream()
                .map(DeclarationGoods::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalValue.compareTo(BigDecimal.ZERO) == 0) {
            return calculateEqual(goodsList);
        }

        return goodsList.stream()
                .map(g -> g.getTotalPrice().divide(totalValue, 6, RoundingMode.HALF_UP))
                .toList();
    }

    private List<BigDecimal> calculateEqual(List<DeclarationGoods> goodsList) {
        BigDecimal ratio = BigDecimal.ONE.divide(new BigDecimal(goodsList.size()), 6, RoundingMode.HALF_UP);
        return goodsList.stream().map(g -> ratio).toList();
    }
}
