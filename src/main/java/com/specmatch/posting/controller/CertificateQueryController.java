package com.specmatch.posting.controller;

import com.specmatch.core.response.ApiResponse;
import com.specmatch.core.response.ListData;
import com.specmatch.posting.dto.response.CertificateResponse;
import com.specmatch.posting.service.CertificateQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CertificateQueryController {

    private final CertificateQueryService certificateQueryService;

    /** 고를 수 있는 자격증 목록 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/certificates")
    public ApiResponse<ListData<CertificateResponse>> getCertificates() {
        return ApiResponse.of(ListData.of(certificateQueryService.getCertificates()));
    }
}
