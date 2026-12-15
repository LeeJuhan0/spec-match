package com.specmatch.posting.domain;

import java.util.List;

/** 규칙별 기준 픽스처 */
public final class CriterionFixture {

    public static final String STAGE = "서류전형";

    private CriterionFixture() {}

    public static ExtractedCriterion minimum(
            String group,
            String target,
            CriterionRoleEnum role,
            CriterionTestEnum test,
            double minimum,
            double points) {
        return new ExtractedCriterion(
                group,
                group,
                target,
                STAGE,
                CriterionCategoryEnum.LANGUAGE,
                role,
                test,
                CriterionRuleEnum.MINIMUM,
                minimum,
                0,
                List.of(),
                List.of(),
                1,
                points,
                ScoreUnitEnum.POINT,
                "");
    }

    public static ExtractedCriterion linear(String group, CriterionTestEnum test, double full, double points) {
        return new ExtractedCriterion(
                group,
                group,
                CriterionEntity.COMMON_TARGET,
                STAGE,
                CriterionCategoryEnum.LANGUAGE,
                CriterionRoleEnum.SCORE,
                test,
                CriterionRuleEnum.LINEAR,
                0,
                full,
                List.of(),
                List.of(),
                1,
                points,
                ScoreUnitEnum.POINT,
                "");
    }

    public static ExtractedCriterion table(String group, CriterionTestEnum test, List<ScoreStep> steps, double points) {
        return new ExtractedCriterion(
                group,
                group,
                CriterionEntity.COMMON_TARGET,
                STAGE,
                CriterionCategoryEnum.KOREAN_HISTORY,
                CriterionRoleEnum.BONUS,
                test,
                CriterionRuleEnum.TABLE,
                0,
                0,
                steps,
                List.of(),
                1,
                points,
                ScoreUnitEnum.PERCENT,
                "");
    }

    public static ExtractedCriterion holding(String group, String target, List<String> names, double points) {
        return holding(group, target, names, points, 1);
    }

    public static ExtractedCriterion holding(
            String group, String target, List<String> names, double points, int maxCount) {
        return new ExtractedCriterion(
                group,
                group,
                target,
                STAGE,
                CriterionCategoryEnum.IT,
                CriterionRoleEnum.BONUS,
                CriterionTestEnum.CERTIFICATE,
                CriterionRuleEnum.HOLDING,
                0,
                0,
                List.of(),
                names,
                maxCount,
                points,
                ScoreUnitEnum.POINT,
                "");
    }
}
