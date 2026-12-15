package com.specmatch.user.dto.response;

import com.specmatch.match.domain.DegreeEnum;
import com.specmatch.match.domain.OpicGradeEnum;
import com.specmatch.user.domain.UserEntity;
import java.util.List;

/** 로그인한 사용자의 이름과 저장한 스펙 */
public record UserResponse(String displayName, Spec spec) {

    public record Spec(
            Integer toeic,
            Integer toeicSpeaking,
            Integer teps,
            Integer toefl,
            OpicGradeEnum opic,
            Integer koreanHistoryGrade,
            DegreeEnum degree,
            List<Long> certificateIds) {}

    public static UserResponse from(UserEntity user) {
        return new UserResponse(
                user.getDisplayName(),
                new Spec(
                        user.getToeic(),
                        user.getToeicSpeaking(),
                        user.getTeps(),
                        user.getToefl(),
                        user.getOpic(),
                        user.getKoreanHistoryGrade(),
                        user.getDegree(),
                        user.certificateIds()));
    }
}
