package com.specmatch.posting.domain;

import java.util.List;

/** 공고문에서 추출한 정량 기준 하나, 저장 전의 값 */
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
        String quote) {}
