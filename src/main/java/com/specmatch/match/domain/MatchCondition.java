package com.specmatch.match.domain;

/** 매칭 결과를 거르고 정렬하는 조건, 비어 있는 값은 조건 없음 */
public record MatchCondition(
        MatchEligibilityEnum eligibility, boolean financial, String region, String jobField, MatchSortEnum sort) {

    /** 지역과 직무와 금융 여부 조건에 맞는지 확인, 지원 자격 조건은 따로 본다 */
    public boolean acceptsPosting(PostingMatch match) {
        if (financial && !match.posting().isFinancial()) {
            return false;
        }
        if (!region.isEmpty() && !match.posting().regionList().contains(region)) {
            return false;
        }
        return jobField.isEmpty() || match.posting().jobFieldList().contains(jobField);
    }

    /** 지원 자격 조건에 맞는지 확인 */
    public boolean acceptsEligibility(PostingMatch match) {
        return switch (eligibility) {
            case ALL -> true;
            case ELIGIBLE -> match.isEligible();
            case INELIGIBLE -> !match.isEligible();
        };
    }
}
