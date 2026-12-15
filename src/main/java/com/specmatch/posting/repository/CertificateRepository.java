package com.specmatch.posting.repository;

import com.specmatch.posting.domain.CertificateEntity;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificateRepository extends JpaRepository<CertificateEntity, Long> {

    List<CertificateEntity> findAllByOrderByNameAsc();

    List<CertificateEntity> findAllByNormalizedNameIn(Collection<String> normalizedNames);
}
