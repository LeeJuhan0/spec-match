package com.specmatch.inquiry.controller;

import com.specmatch.core.response.ApiResponse;
import com.specmatch.inquiry.dto.request.InquiryCreateRequest;
import com.specmatch.inquiry.dto.response.InquiryResponse;
import com.specmatch.inquiry.service.InquirySubmitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class InquiryController {

    private final InquirySubmitService inquirySubmitService;

    /** 문의 남기기 */
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/api/v1/inquiries")
    public ApiResponse<InquiryResponse> submit(@Valid @RequestBody InquiryCreateRequest request) {
        return ApiResponse.of(inquirySubmitService.submit(request));
    }
}
