package com.specmatch.user.service;

import com.specmatch.core.config.SecurityConfig;
import com.specmatch.user.dto.response.LoginOptionsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Service;

/** 로그인 수단 조회 */
@Service
@RequiredArgsConstructor
public class UserQueryService {

    private final ObjectProvider<ClientRegistrationRepository> clientRegistrations;

    /** 구글 로그인이 설정된 환경인지 확인 */
    public LoginOptionsResponse getLoginOptions() {
        ClientRegistrationRepository registrations = clientRegistrations.getIfAvailable();
        return new LoginOptionsResponse(
                registrations != null && registrations.findByRegistrationId(SecurityConfig.GOOGLE) != null);
    }
}
