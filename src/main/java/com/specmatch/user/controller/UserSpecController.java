package com.specmatch.user.controller;

import com.specmatch.core.response.ApiResponse;
import com.specmatch.user.dto.request.UserSpecRequest;
import com.specmatch.user.dto.response.UserResponse;
import com.specmatch.user.service.UserSpecService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserSpecController {

    private final UserSpecService userSpecService;

    /** 로그인한 사용자의 이름과 저장한 스펙 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/users/me")
    public ApiResponse<UserResponse> getMe(@AuthenticationPrincipal OidcUser principal) {
        return ApiResponse.of(userSpecService.getOrRegister(principal.getSubject(), principal.getFullName()));
    }

    /** 내 스펙 저장 */
    @ResponseStatus(HttpStatus.OK)
    @PutMapping("/api/v1/users/me/spec")
    public ApiResponse<UserResponse> saveSpec(
            @AuthenticationPrincipal OidcUser principal, @Valid @RequestBody UserSpecRequest request) {
        return ApiResponse.of(userSpecService.saveSpec(principal.getSubject(), request));
    }
}
