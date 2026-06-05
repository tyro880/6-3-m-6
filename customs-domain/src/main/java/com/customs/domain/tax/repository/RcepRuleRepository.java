package com.customs.domain.tax.repository;

import com.customs.domain.tax.entity.RcepRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RcepRuleRepository extends JpaRepository<RcepRule, UUID> {

    Page<RcepRule> findByIsActiveTrue(Pageable pageable);

    @Query("SELECT r FROM RcepRule r WHERE r.originCountry = :originCountry " +
            "AND r.destinationCountry = :destCountry " +
            "AND r.isActive = true " +
            "AND r.effectiveDate <= :date " +
            "AND (r.expiryDate IS NULL OR r.expiryDate >= :date) " +
            "AND :hsCode LIKE CONCAT(r.hsCodePrefix, '%') " +
            "ORDER BY LENGTH(r.hsCodePrefix) DESC")
    List<RcepRule> findApplicableRules(
            @Param("hsCode") String hsCode,
            @Param("originCountry") String originCountry,
            @Param("destCountry") String destinationCountry,
            @Param("date") LocalDate date);

    List<RcepRule> findByOriginCountryAndIsActiveTrue(String originCountry);
}
