package com.specmatch.posting.service;

import com.specmatch.posting.dto.response.CertificateResponse;
import com.specmatch.posting.repository.CertificateRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 자격증 마스터 조회 */
@Service
@RequiredArgsConstructor
public class CertificateQueryService {

    private final CertificateRepository certificateRepository;

    /** 이름순 자격증 목록 */
    @Transactional(readOnly = true)
    public List<CertificateResponse> getCertificates() {
        return certificateRepository.findAllByOrderByNameAsc().stream()
                .map(CertificateResponse::from)
                .toList();
    }
}
