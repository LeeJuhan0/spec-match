package com.specmatch.inquiry.dto.request;

import com.specmatch.inquiry.domain.InquiryEntity;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

/** 문의 내용과 선택으로 남기는 연락처 */
public record InquiryCreateRequest(@NotBlank String content, String contact) {

    public InquiryEntity toInquiry(Instant createdAt) {
        return InquiryEntity.create(content, contact, createdAt);
    }
}
