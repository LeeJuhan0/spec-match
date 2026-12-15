package com.specmatch.match.domain;

import com.specmatch.posting.domain.CriterionEntity;
import com.specmatch.posting.domain.CriterionRoleEnum;
import java.util.List;

/** 하나만 충족하면 되는 기준 묶음의 결과, 가장 유리한 항목을 취한다 */
public record GroupMatch(
        CriterionEntity first, boolean satisfied, double earned, double max, List<CriterionMatch> items) {

    /** 같은 묶음의 기준별 결과에서 최선의 값 선택 */
    public static GroupMatch of(List<CriterionMatch> items) {
        return new GroupMatch(
                items.getFirst().criterion(),
                items.stream().anyMatch(item -> item.score().satisfied()),
                items.stream().mapToDouble(item -> item.score().earned()).max().orElse(0),
                items.stream()
                        .mapToDouble(item -> item.criterion().maxPoints())
                        .max()
                        .orElse(0),
                items);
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
