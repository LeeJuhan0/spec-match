package com.specmatch.match.domain;

import com.specmatch.posting.domain.PostingStageEntity;
import com.specmatch.posting.domain.ScoreUnitEnum;
import java.util.List;

/** 전형 단계 하나에서 정량 항목으로 받은 점수와 받을 수 있는 점수 */
public record StageMatch(PostingStageEntity stage, double earned, double max) {

    /** 그 전형에 속한 점수 단위 묶음만 합산 */
    public static StageMatch of(PostingStageEntity stage, List<GroupMatch> scores) {
        List<GroupMatch> groups = scores.stream()
                .filter(group -> group.first().getStage().equals(stage.getName()))
                .filter(group -> group.first().getUnit() == ScoreUnitEnum.POINT)
                .toList();
        return new StageMatch(
                stage,
                groups.stream().mapToDouble(GroupMatch::earned).sum(),
                groups.stream().mapToDouble(GroupMatch::max).sum());
    }
}
