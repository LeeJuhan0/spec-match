package com.specmatch.core.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/** 로그인 없이 쓰는 화면과 API 는 열어 두고, 내 정보 API 만 구글 로그인을 요구 */
@Configuration
public class SecurityConfig {

    public static final String GOOGLE = "google";

    /** 구글 클라이언트 값이 설정된 환경에서만 로그인 등록 */
    @Bean
    @ConditionalOnExpression("!'${specmatch.google.client-id:}'.isEmpty()")
    public ClientRegistrationRepository clientRegistrationRepository(
            @Value("${specmatch.google.client-id}") String clientId,
            @Value("${specmatch.google.client-secret}") String clientSecret) {
        return new InMemoryClientRegistrationRepository(CommonOAuth2Provider.GOOGLE
                .getBuilder(GOOGLE)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .scope("openid", "profile")
                .build());
    }

    /** 세션 로그인, 인증이 없으면 화면 이동 대신 401 응답 */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, ObjectProvider<ClientRegistrationRepository> clientRegistrations) throws Exception {
        http.authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/v1/users/**")
                        .authenticated()
                        .anyRequest()
                        .permitAll())
                .csrf(csrf -> csrf.spa()
                        .ignoringRequestMatchers("/api/v1/matches", "/api/v1/match-jobs", "/api/v1/inquiries"))
                .exceptionHandling(handling ->
                        handling.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .logout(logout -> logout.logoutSuccessUrl("/"));
        if (clientRegistrations.getIfAvailable() != null) {
            http.oauth2Login(login -> login.defaultSuccessUrl("/", true));
        }
        return http.build();
    }
}
