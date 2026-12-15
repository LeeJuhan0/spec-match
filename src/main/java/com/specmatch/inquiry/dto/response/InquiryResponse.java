package com.specmatch.inquiry.dto.response;

import com.specmatch.inquiry.domain.InquiryEntity;
import java.time.Instant;

/** 접수된 문의의 번호와 시각 */
public record InquiryResponse(Long id, Instant createdAt) {

    public static InquiryResponse from(InquiryEntity inquiry) {
        return new InquiryResponse(inquiry.getId(), inquiry.getCreatedAt());
    }
}
