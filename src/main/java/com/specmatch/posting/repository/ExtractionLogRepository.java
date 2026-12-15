package com.specmatch.posting.repository;

import com.specmatch.posting.domain.ExtractionLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExtractionLogRepository extends JpaRepository<ExtractionLogEntity, Long> {}
