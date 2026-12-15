package com.specmatch.user.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.specmatch.support.IntegrationTestSupport;
import com.specmatch.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

class UserSpecAcceptanceTest extends IntegrationTestSupport {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void resetUsers() {
        userRepository.deleteAll();
    }

    @Test
    void 로그인하지_않으면_내_정보는_401_이고_매칭은_그대로_된다() throws Exception {
        mockMvc.perform(get("/api/v1/users/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/postings")).andExpect(status().isOk());
    }

    @Test
    void 로그인하면_등록되고_저장한_스펙을_다시_받는다() throws Exception {
        mockMvc.perform(get("/api/v1/users/me").with(google()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.displayName").value("홍길동"))
                .andExpect(jsonPath("$.data.spec.certificateIds").isEmpty());

        mockMvc.perform(
                        put("/api/v1/users/me/spec")
                                .with(google())
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                        {"toeic": 850, "opic": "IM2", "koreanHistoryGrade": 2, "degree": "BACHELOR", "certificateIds": []}
                        """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/me").with(google()))
                .andExpect(jsonPath("$.data.spec.toeic").value(850))
                .andExpect(jsonPath("$.data.spec.opic").value("IM2"));
    }

    @Test
    void 범위를_벗어난_스펙은_저장하지_않는다() throws Exception {
        mockMvc.perform(get("/api/v1/users/me").with(google())).andExpect(status().isOk());

        mockMvc.perform(
                        put("/api/v1/users/me/spec")
                                .with(google())
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                        {"toeic": 1200, "certificateIds": []}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_SCORE"));
    }

    private RequestPostProcessor google() {
        return oidcLogin().idToken(token -> token.subject("google-subject-1").claim("name", "홍길동"));
    }
}
