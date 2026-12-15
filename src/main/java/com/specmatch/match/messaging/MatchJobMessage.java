package com.specmatch.match.messaging;

import com.specmatch.match.domain.ApplicantSpec;
import com.specmatch.match.domain.DegreeEnum;
import com.specmatch.match.domain.OpicGradeEnum;
import com.specmatch.posting.domain.CriterionEntity;
import java.util.List;
import java.util.Map;

/** 큐로 넘기는 매칭 작업, 작업 번호와 입력값 */
public record MatchJobMessage(
        String jobId,
        Integer toeic,
        Integer toeicSpeaking,
        Integer teps,
        Integer toefl,
        OpicGradeEnum opic,
        Integer koreanHistoryGrade,
        DegreeEnum degree,
        List<Long> certificateIds,
        Map<String, String> targets) {

    public ApplicantSpec toApplicantSpec() {
        return ApplicantSpec.of(toeic, toeicSpeaking, teps, toefl, opic, koreanHistoryGrade, degree, certificateIds);
    }

    /** 공고에서 고른 모집 분야, 고르지 않았으면 공통 */
    public String targetOf(String noticeId) {
        return targets.getOrDefault(noticeId, CriterionEntity.COMMON_TARGET);
    }
}
