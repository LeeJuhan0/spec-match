package com.specmatch.match.controller;

import com.specmatch.core.response.ApiResponse;
import com.specmatch.match.dto.request.MatchRequest;
import com.specmatch.match.dto.response.MatchJobResponse;
import com.specmatch.match.service.MatchJobSubmitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MatchJobSubmitController {

    private final MatchJobSubmitService matchJobSubmitService;

    /** 매칭을 큐에 접수하고 작업 번호 반환 */
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PostMapping("/api/v1/match-jobs")
    public ApiResponse<MatchJobResponse> submit(@Valid @RequestBody MatchRequest request) {
        return ApiResponse.of(matchJobSubmitService.submit(request));
    }
}
