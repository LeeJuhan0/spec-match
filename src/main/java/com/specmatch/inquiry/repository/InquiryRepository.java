package com.specmatch.inquiry.repository;

import com.specmatch.inquiry.domain.InquiryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<InquiryEntity, Long> {}
