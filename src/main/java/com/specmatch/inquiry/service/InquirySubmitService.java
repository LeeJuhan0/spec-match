package com.specmatch.inquiry.service;

import com.specmatch.inquiry.dto.request.InquiryCreateRequest;
import com.specmatch.inquiry.dto.response.InquiryResponse;
import com.specmatch.inquiry.repository.InquiryRepository;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 문의 접수 */
@Service
@RequiredArgsConstructor
public class InquirySubmitService {

    private final InquiryRepository inquiryRepository;
    private final Clock clock;

    /** 문의 저장 */
    @Transactional
    public InquiryResponse submit(InquiryCreateRequest request) {
        return InquiryResponse.from(inquiryRepository.save(request.toInquiry(clock.instant())));
    }
}
