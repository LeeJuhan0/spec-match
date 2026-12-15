package com.specmatch.posting.dto.response;

import com.specmatch.posting.domain.CertificateEntity;

/** 고를 수 있는 자격증 한 건 */
public record CertificateResponse(Long id, String name) {

    public static CertificateResponse from(CertificateEntity certificate) {
        return new CertificateResponse(certificate.getId(), certificate.getName());
    }
}
