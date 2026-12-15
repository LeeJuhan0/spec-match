package com.specmatch.match.domain;

import com.specmatch.posting.domain.PostingEntity;
import com.specmatch.posting.domain.ScoreUnitEnum;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

/** 공고 한 건에 대한 지원 자격 충족 여부와 정량 충족률 */
public record PostingMatch(
        PostingEntity posting,
        String target,
        List<GroupMatch> requirements,
        List<GroupMatch> scores,
        List<StageMatch> stages) {

    /** 선택한 모집 분야의 기준을 묶음별로 평가 */
    public static PostingMatch of(PostingEntity posting, ApplicantSpec spec, String target) {
        List<GroupMatch> groups = posting.criteriaFor(target).stream()
                .map(criterion -> new CriterionMatch(criterion, spec.hasInputFor(criterion), spec.scoreOf(criterion)))
                .collect(Collectors.groupingBy(
                        match -> match.criterion().getRole() + "|"
                                + match.criterion().getStage() + "|"
                                + match.criterion().getGroup(),
                        LinkedHashMap::new,
                        Collectors.toList()))
                .values()
                .stream()
                .map(GroupMatch::of)
                .toList();
        List<GroupMatch> scores = groups.stream().filter(GroupMatch::isScored).toList();
        return new PostingMatch(
                posting,
                target,
                groups.stream().filter(GroupMatch::isRequirement).toList(),
                scores,
                posting.stages().stream()
                        .map(stage -> StageMatch.of(stage, scores))
                        .toList());
    }

    /** 지원 자격 묶음을 모두 충족했는지 확인 */
    public boolean isEligible() {
        return requirements.stream().allMatch(GroupMatch::satisfied);
    }

    /** 배점 비중을 반영한 충족률. 점수 단위 묶음의 받은 점수 합을 만점 합으로 나눈다 */
    public double percent() {
        List<GroupMatch> points = scores.stream()
                .filter(group -> group.first().getUnit() == ScoreUnitEnum.POINT)
                .toList();
        if (points.isEmpty()) {
            return percentOfRatios();
        }
        double earned = points.stream().mapToDouble(GroupMatch::earned).sum();
        double max = points.stream().mapToDouble(GroupMatch::max).sum();
        return Math.round(earned / max * 1000) / 10.0;
    }

    /** 퍼센트 가점만 있는 공고는 묶음별 비율의 평균 */
    private double percentOfRatios() {
        double average =
                scores.stream().mapToDouble(GroupMatch::ratio).average().orElse(0);
        return Math.round(average * 1000) / 10.0;
    }
}
