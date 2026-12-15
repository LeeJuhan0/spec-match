package com.specmatch.match.controller;

import com.specmatch.core.response.ApiResponse;
import com.specmatch.match.dto.response.MatchJobResponse;
import com.specmatch.match.service.MatchJobQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MatchJobQueryController {

    private final MatchJobQueryService matchJobQueryService;

    /** 매칭 작업의 상태와 결과 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/match-jobs/{jobId}")
    public ApiResponse<MatchJobResponse> getJob(@PathVariable String jobId) {
        return ApiResponse.of(matchJobQueryService.getJob(jobId));
    }
}
