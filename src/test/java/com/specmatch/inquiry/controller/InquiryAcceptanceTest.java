package com.specmatch.inquiry.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.specmatch.inquiry.repository.InquiryRepository;
import com.specmatch.support.IntegrationTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class InquiryAcceptanceTest extends IntegrationTestSupport {

    @Autowired
    private InquiryRepository inquiryRepository;

    @BeforeEach
    void resetInquiries() {
        inquiryRepository.deleteAll();
    }

    @Test
    void 로그인하지_않아도_문의를_남기면_저장된다() throws Exception {
        mockMvc.perform(
                        post("/api/v1/inquiries")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                        {"content": "실용글쓰기 자격증도 넣어 주세요.", "contact": ""}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").isNumber());

        assertThat(inquiryRepository.findAll()).singleElement().satisfies(inquiry -> {
            assertThat(inquiry.getContent()).isEqualTo("실용글쓰기 자격증도 넣어 주세요.");
            assertThat(inquiry.getContact()).isNull();
        });
    }

    @Test
    void 내용이_비었거나_2000자를_넘으면_400_이고_저장하지_않는다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"content": "  "}
                        """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"content": "%s"}
                        """
                                .formatted("가".repeat(2001))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INQUIRY_TOO_LONG"));

        assertThat(inquiryRepository.count()).isZero();
    }
}
