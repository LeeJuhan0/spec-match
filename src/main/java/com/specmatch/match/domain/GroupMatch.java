package com.specmatch.match.domain;

import com.specmatch.posting.domain.CriterionCombineEnum;
import com.specmatch.posting.domain.CriterionEntity;
import com.specmatch.posting.domain.CriterionRoleEnum;
import java.util.List;
import java.util.stream.DoubleStream;

/** 기준 묶음의 결과. 하나만 인정하는 묶음은 가장 유리한 항목을, 합산하는 묶음은 합을 취한다 */
public record GroupMatch(
        CriterionEntity first, boolean satisfied, double earned, double max, List<CriterionMatch> items) {

    /** 묶음 방식에 따라 가장 높은 하나를 고르거나 더한다. 묶음 만점이 있으면 그 값을 넘지 않는다 */
    public static GroupMatch of(List<CriterionMatch> items) {
        CriterionEntity first = items.getFirst().criterion();
        boolean sums = first.getCombine() == CriterionCombineEnum.SUM;
        double earned = combine(items.stream().mapToDouble(item -> item.score().earned()), sums);
        double reachable =
                combine(items.stream().mapToDouble(item -> item.criterion().maxPoints()), sums);
        double max = first.getGroupMax() > 0 ? first.getGroupMax() : reachable;
        return new GroupMatch(
                first, items.stream().anyMatch(item -> item.score().satisfied()), Math.min(earned, max), max, items);
    }

    private static double combine(DoubleStream values, boolean sums) {
        if (sums) {
            return values.sum();
        }
        return values.max().orElse(0);
    }

    /** 충족하지 못하면 지원할 수 없는 묶음인지 확인 */
    public boolean isRequirement() {
        return first.getRole() == CriterionRoleEnum.REQUIREMENT;
    }

    /** 점수가 걸린 묶음인지 확인 */
    public boolean isScored() {
        return !isRequirement() && max > 0;
    }

    /** 만점 대비 받은 점수의 비율 */
    public double ratio() {
        return earned / max;
    }
}
