package com.specmatch.match.dto.request;

import com.specmatch.match.domain.ApplicantSpec;
import com.specmatch.match.domain.DegreeEnum;
import com.specmatch.match.domain.OpicGradeEnum;
import com.specmatch.match.messaging.MatchJobMessage;
import com.specmatch.posting.domain.CriterionEntity;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/** 지원자가 입력한 스펙과 공고별로 고른 모집 분야 */
public record MatchRequest(
        Integer toeic,
        Integer toeicSpeaking,
        Integer teps,
        Integer toefl,
        OpicGradeEnum opic,
        Integer koreanHistoryGrade,
        DegreeEnum degree,
        @NotNull List<Long> certificateIds,
        @NotNull Map<String, String> targets) {

    public ApplicantSpec toApplicantSpec() {
        return ApplicantSpec.of(toeic, toeicSpeaking, teps, toefl, opic, koreanHistoryGrade, degree, certificateIds);
    }

    /** 공고에서 고른 모집 분야, 고르지 않았으면 공통 */
    public String targetOf(String noticeId) {
        return targets.getOrDefault(noticeId, CriterionEntity.COMMON_TARGET);
    }

    /** 큐로 넘길 메시지 생성 */
    public MatchJobMessage toMessage(String jobId) {
        return new MatchJobMessage(
                jobId, toeic, toeicSpeaking, teps, toefl, opic, koreanHistoryGrade, degree, certificateIds, targets);
    }
}
