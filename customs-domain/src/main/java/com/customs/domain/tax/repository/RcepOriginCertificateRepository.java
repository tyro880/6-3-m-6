package com.customs.domain.tax.repository;

import com.customs.domain.tax.entity.RcepOriginCertificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RcepOriginCertificateRepository extends JpaRepository<RcepOriginCertificate, UUID> {

    Optional<RcepOriginCertificate> findByDeclarationGoodsId(UUID declarationGoodsId);

    Optional<RcepOriginCertificate> findByCertificateNo(String certificateNo);

    List<RcepOriginCertificate> findByVerificationStatus(String status);
}
