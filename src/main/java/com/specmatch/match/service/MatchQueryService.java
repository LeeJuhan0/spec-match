package com.specmatch.match.service;

import com.specmatch.match.domain.ApplicantSpec;
import com.specmatch.match.domain.PostingMatch;
import com.specmatch.match.dto.request.MatchRequest;
import com.specmatch.match.dto.response.MatchResponse;
import com.specmatch.posting.domain.CertificateEntity;
import com.specmatch.posting.domain.Postings;
import com.specmatch.posting.repository.CertificateRepository;
import com.specmatch.posting.repository.PostingRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 입력한 스펙과 공개된 공고의 매칭 */
@Service
@RequiredArgsConstructor
public class MatchQueryService {

    private final PostingRepository postingRepository;
    private final CertificateRepository certificateRepository;

    /** 공고마다 지원 자격과 정량 충족률 계산, 입력값은 저장하지 않는다 */
    @Transactional(readOnly = true)
    public List<MatchResponse> match(MatchRequest request) {
        ApplicantSpec spec = request.toApplicantSpec();
        List<CertificateEntity> certificates = certificateRepository.findAll();
        return new Postings(postingRepository.findAllPublished())
                .latestPerOrganization().stream()
                        .map(posting -> PostingMatch.of(posting, spec, request.targetOf(posting.getNoticeId())))
                        .map(match -> MatchResponse.of(match, certificates, spec.certificateIds()))
                        .toList();
    }
}
