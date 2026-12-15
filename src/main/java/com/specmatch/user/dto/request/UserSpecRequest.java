package com.specmatch.user.dto.request;

import com.specmatch.match.domain.DegreeEnum;
import com.specmatch.match.domain.OpicGradeEnum;
import com.specmatch.user.domain.UserEntity;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;

/** 저장할 스펙 전체 */
public record UserSpecRequest(
        Integer toeic,
        Integer toeicSpeaking,
        Integer teps,
        Integer toefl,
        OpicGradeEnum opic,
        Integer koreanHistoryGrade,
        DegreeEnum degree,
        @NotNull List<Long> certificateIds) {

    /** 사용자의 스펙을 이 요청 값으로 교체 */
    public void applyTo(UserEntity user, Instant now) {
        user.updateSpec(toeic, toeicSpeaking, teps, toefl, opic, koreanHistoryGrade, degree, certificateIds, now);
    }
}
