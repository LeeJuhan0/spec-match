package com.specmatch.match.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.specmatch.match.domain.MatchJobEntity;
import com.specmatch.match.domain.MatchJobStatusEnum;

/** 매칭 작업의 상태, 끝났으면 결과 목록 포함 */
public record MatchJobResponse(
        String jobId,
        MatchJobStatusEnum status,
        @JsonRawValue @JsonInclude(JsonInclude.Include.NON_NULL) String items) {

    public static MatchJobResponse from(MatchJobEntity job) {
        return new MatchJobResponse(job.getId(), job.getStatus(), job.getResultJson());
    }
}
