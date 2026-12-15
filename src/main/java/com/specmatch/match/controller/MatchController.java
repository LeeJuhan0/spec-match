package com.specmatch.match.controller;

import com.specmatch.core.response.ApiResponse;
import com.specmatch.core.response.ListData;
import com.specmatch.match.dto.request.MatchRequest;
import com.specmatch.match.dto.response.MatchResponse;
import com.specmatch.match.service.MatchQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MatchController {

    private final MatchQueryService matchQueryService;

    /** 스펙으로 공고별 매칭 결과 계산 */
    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/api/v1/matches")
    public ApiResponse<ListData<MatchResponse>> match(@Valid @RequestBody MatchRequest request) {
        return ApiResponse.of(ListData.of(matchQueryService.match(request)));
    }
}
