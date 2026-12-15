package com.specmatch.match.dto.response;

import com.specmatch.core.response.PageData;
import com.specmatch.match.domain.MatchBoard;
import com.specmatch.match.domain.MatchCondition;
import com.specmatch.match.domain.PostingMatch;
import com.specmatch.posting.domain.CertificateEntity;
import java.util.List;
import java.util.Set;

/** 매칭 결과 한 페이지와 화면의 거르기 선택지, 지원 자격별 건수 */
public record MatchPageResponse(
        PageData<MatchResponse> matches, Counts counts, List<String> regions, List<String> jobFields) {

    /** 지역, 직무, 금융 조건 안에서의 지원 자격별 건수 */
    public record Counts(long all, long eligible, long ineligible) {}

    public static MatchPageResponse of(
            MatchBoard board,
            MatchCondition condition,
            int page,
            List<CertificateEntity> certificates,
            Set<Long> ownedIds) {
        List<PostingMatch> within = board.within(condition);
        long eligible = within.stream().filter(PostingMatch::isEligible).count();
        return new MatchPageResponse(
                PageData.of(
                        board.page(condition, page).stream()
                                .map(match -> MatchResponse.of(match, certificates, ownedIds))
                                .toList(),
                        page,
                        MatchBoard.PAGE_SIZE,
                        board.filtered(condition).size()),
                new Counts(within.size(), eligible, within.size() - eligible),
                board.regions(),
                board.jobFields());
    }
}
