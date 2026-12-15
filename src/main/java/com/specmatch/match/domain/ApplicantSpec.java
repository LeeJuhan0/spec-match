package com.specmatch.match.domain;

import com.specmatch.core.exception.ClientErrorException;
import com.specmatch.core.exception.code.ClientErrorCode;
import com.specmatch.posting.domain.CriterionEntity;
import com.specmatch.posting.domain.CriterionScore;
import com.specmatch.posting.domain.CriterionTestEnum;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 지원자의 정량 스펙, 통일 척도의 성적과 보유 자격증 식별자 */
public record ApplicantSpec(Map<CriterionTestEnum, Double> scores, Set<Long> certificateIds) {

    private static final int KOREAN_HISTORY_GRADES = 6;

    /** 입력값을 범위 검사 후 통일 척도로 변환 */
    public static ApplicantSpec of(
            Integer toeic,
            Integer toeicSpeaking,
            Integer teps,
            Integer toefl,
            OpicGradeEnum opic,
            Integer koreanHistoryGrade,
            DegreeEnum degree,
            List<Long> certificateIds) {
        Map<CriterionTestEnum, Double> scores = new EnumMap<>(CriterionTestEnum.class);
        putScore(scores, CriterionTestEnum.TOEIC, "toeic", toeic, 0, 990);
        putScore(scores, CriterionTestEnum.TOEIC_SPEAKING, "toeicSpeaking", toeicSpeaking, 0, 200);
        putScore(scores, CriterionTestEnum.TEPS, "teps", teps, 0, 600);
        putScore(scores, CriterionTestEnum.TOEFL, "toefl", toefl, 0, 120);
        putKoreanHistory(scores, koreanHistoryGrade);
        putRank(scores, CriterionTestEnum.OPIC, opic);
        putRank(scores, CriterionTestEnum.DEGREE, degree);
        return new ApplicantSpec(scores, Set.copyOf(certificateIds));
    }

    /** 기준에 넣을 값을 입력했는지 확인, 자격증은 하나라도 골랐는지 */
    public boolean hasInputFor(CriterionEntity criterion) {
        if (criterion.requiresHolding()) {
            return !certificateIds.isEmpty();
        }
        return scores.containsKey(criterion.getTest());
    }

    /** 기준 하나에 대한 충족 여부와 점수 */
    public CriterionScore scoreOf(CriterionEntity criterion) {
        if (criterion.requiresHolding()) {
            return criterion.scoreOfHolding(certificateIds);
        }
        if (!scores.containsKey(criterion.getTest())) {
            return CriterionScore.unsatisfied();
        }
        return criterion.scoreOfValue(scores.get(criterion.getTest()));
    }

    private static void putScore(
            Map<CriterionTestEnum, Double> scores,
            CriterionTestEnum test,
            String field,
            Integer value,
            int min,
            int max) {
        if (value == null) {
            return;
        }
        if (value < min || value > max) {
            throw new ClientErrorException(
                    ClientErrorCode.INVALID_SCORE,
                    List.of(Map.of("field", field, "reason", "%d 부터 %d 사이의 값만 입력할 수 있습니다.".formatted(min, max))));
        }
        scores.put(test, value.doubleValue());
    }

    private static void putKoreanHistory(Map<CriterionTestEnum, Double> scores, Integer grade) {
        if (grade == null) {
            return;
        }
        putScore(scores, CriterionTestEnum.KOREAN_HISTORY, "koreanHistoryGrade", grade, 1, KOREAN_HISTORY_GRADES);
        scores.put(CriterionTestEnum.KOREAN_HISTORY, (double) (KOREAN_HISTORY_GRADES + 1 - grade));
    }

    private static void putRank(Map<CriterionTestEnum, Double> scores, CriterionTestEnum test, Enum<?> grade) {
        if (grade == null) {
            return;
        }
        scores.put(test, (double) (grade.ordinal() + 1));
    }
}
