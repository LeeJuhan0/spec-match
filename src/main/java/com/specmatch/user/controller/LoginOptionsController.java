package com.specmatch.user.controller;

import com.specmatch.core.response.ApiResponse;
import com.specmatch.user.dto.response.LoginOptionsResponse;
import com.specmatch.user.service.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class LoginOptionsController {

    private final UserQueryService userQueryService;

    /** 쓸 수 있는 로그인 수단 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/login-options")
    public ApiResponse<LoginOptionsResponse> getLoginOptions() {
        return ApiResponse.of(userQueryService.getLoginOptions());
    }
}
