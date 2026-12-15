package com.specmatch.match.dto.request;

import com.specmatch.match.domain.MatchCondition;
import com.specmatch.match.domain.MatchEligibilityEnum;
import com.specmatch.match.domain.MatchSortEnum;

/** 쿼리로 받는 거르기와 정렬 조건, 빠진 값은 조건 없음 */
public record MatchConditionRequest(
        Integer page,
        MatchEligibilityEnum eligibility,
        Boolean financial,
        String region,
        String jobField,
        MatchSortEnum sort) {

    public MatchCondition toCondition() {
        return new MatchCondition(
                eligibility == null ? MatchEligibilityEnum.ALL : eligibility,
                Boolean.TRUE.equals(financial),
                region == null ? "" : region,
                jobField == null ? "" : jobField,
                sort == null ? MatchSortEnum.PERCENT : sort);
    }

    /** 0 부터 세는 페이지 번호 */
    public int pageNumber() {
        return page == null ? 0 : Math.max(page, 0);
    }
}
