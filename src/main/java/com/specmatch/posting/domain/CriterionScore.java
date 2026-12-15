package com.specmatch.posting.domain;

/** 기준 하나의 충족 여부와 받은 점수 */
public record CriterionScore(boolean satisfied, double earned) {

    /** 충족하지 못한 결과 */
    public static CriterionScore unsatisfied() {
        return new CriterionScore(false, 0);
    }
}
