package com.specmatch.posting.domain;

import java.util.List;

/** 공고문에서 추출한 정량 기준 하나, 저장 전의 값. 묶음 방식과 묶음 만점은 빠질 수 있다 */
public record ExtractedCriterion(
        String label,
        String group,
        String target,
        String stage,
        CriterionCategoryEnum category,
        CriterionRoleEnum role,
        CriterionTestEnum test,
        CriterionRuleEnum rule,
        double minimum,
        double full,
        List<ScoreStep> steps,
        List<String> names,
        int maxCount,
        double points,
        ScoreUnitEnum unit,
        CriterionCombineEnum combine,
        Double groupMax,
        String quote) {

    /** 묶음 안에서 점수를 더하는지, 적혀 있지 않으면 가장 높은 하나만 */
    public CriterionCombineEnum combineOrBest() {
        return combine == null ? CriterionCombineEnum.BEST : combine;
    }

    /** 묶음 만점, 적혀 있지 않으면 0 */
    public double groupMaxOrZero() {
        return groupMax == null ? 0 : groupMax;
    }
}
