package com.customs.domain.classification.repository;

import com.customs.common.enums.ReviewStatus;
import com.customs.domain.classification.entity.HsClassificationResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface HsClassificationResultRepository extends JpaRepository<HsClassificationResult, UUID> {

    Page<HsClassificationResult> findByReviewStatus(ReviewStatus status, Pageable pageable);

    Optional<HsClassificationResult> findTopByDeclarationGoodsIdOrderByCreatedAtDesc(UUID declarationGoodsId);

    long countByReviewStatus(ReviewStatus status);

    long countByReviewStatusAndCreatedAtAfter(ReviewStatus status, LocalDateTime after);

    @Query("SELECT COUNT(r) FROM HsClassificationResult r WHERE r.reviewStatus = 'APPROVED' " +
            "AND r.createdAt >= :since")
    long countApprovedSince(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(r) FROM HsClassificationResult r WHERE r.reviewStatus = 'REJECTED' " +
            "AND r.createdAt >= :since")
    long countRejectedSince(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(r) FROM HsClassificationResult r WHERE r.reviewStatus IN ('APPROVED','REJECTED') " +
            "AND r.createdAt >= :since")
    long countReviewedSince(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(r) FROM HsClassificationResult r WHERE r.reviewStatus = 'APPROVED' " +
            "AND r.selectedHsCode = (SELECT SUBSTRING(r.candidates, 1, 1) FROM HsClassificationResult r2 WHERE r2.id = r.id) " +
            "AND r.createdAt >= :since")
    long countTopOneMatchSince(@Param("since") LocalDateTime since);
}
