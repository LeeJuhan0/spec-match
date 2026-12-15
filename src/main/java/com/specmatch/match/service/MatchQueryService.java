package com.specmatch.match.service;

import com.specmatch.match.domain.ApplicantSpec;
import com.specmatch.match.domain.MatchBoard;
import com.specmatch.match.domain.PostingMatch;
import com.specmatch.match.dto.request.MatchConditionRequest;
import com.specmatch.match.dto.request.MatchRequest;
import com.specmatch.match.dto.response.MatchPageResponse;
import com.specmatch.posting.domain.PublishedCatalog;
import com.specmatch.posting.repository.PostingCatalog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 입력한 스펙과 공개된 공고의 매칭 */
@Service
@RequiredArgsConstructor
public class MatchQueryService {

    private final PostingCatalog postingCatalog;

    /** 읽어 둔 공고 전체를 계산한 뒤 조건으로 거르고 정렬해 20건 한 페이지 반환, 입력값은 저장하지 않는다 */
    @Transactional(readOnly = true)
    public MatchPageResponse match(MatchRequest request, MatchConditionRequest condition) {
        ApplicantSpec spec = request.toApplicantSpec();
        PublishedCatalog catalog = postingCatalog.get();
        MatchBoard board = new MatchBoard(catalog.postings().stream()
                .map(posting -> PostingMatch.of(posting, spec, request.targetOf(posting.getNoticeId())))
                .toList());
        return MatchPageResponse.of(
                board, condition.toCondition(), condition.pageNumber(), catalog.certificates(), spec.certificateIds());
    }
}
