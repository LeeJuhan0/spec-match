package com.specmatch.match.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.specmatch.posting.domain.CertificateEntity;
import com.specmatch.posting.domain.Certificates;
import com.specmatch.posting.domain.ExtractedCriteria;
import com.specmatch.posting.domain.NoticeDetail;
import com.specmatch.posting.domain.PostingEntity;
import com.specmatch.posting.domain.PostingFixture;
import com.specmatch.support.IntegrationTestSupport;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;

class MatchAcceptanceTest extends IntegrationTestSupport {

    @Test
    void 스펙을_보내면_공개된_공고의_충족률을_받는다() throws Exception {
        Long certificateId = savePublished("1");

        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                        {"toeic": 850, "koreanHistoryGrade": 2, "certificateIds": [%d], "targets": {"1": "전산"}}
                        """
                                        .formatted(certificateId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.matches.items[0].eligible").value(true))
                .andExpect(jsonPath("$.data.matches.totalElements").value(1))
                .andExpect(jsonPath("$.data.counts.eligible").value(1))
                .andExpect(jsonPath("$.data.regions[0]").value("서울"))
                .andExpect(jsonPath("$.data.matches.items[0].percent").value(87.9))
                .andExpect(jsonPath("$.data.matches.items[0].scores[0].earned").value(25.76))
                .andExpect(
                        jsonPath("$.data.matches.items[0].stages[0].carryOver").value("다음 전형에 반영하지 않음"))
                .andExpect(jsonPath("$.data.matches.items[0].stages[0].earned").value(30.76))
                .andExpect(jsonPath("$.data.matches.items[0].scores[2].items[0].certificates[0]")
                        .value("정보처리기사"));
    }

    @Test
    void 범위를_벗어난_성적은_400_과_필드_사유로_답한다() throws Exception {
        mockMvc.perform(
                        post("/api/v1/matches")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                        {"toeic": 1200, "certificateIds": [], "targets": {}}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_SCORE"))
                .andExpect(jsonPath("$.error.details[0].field").value("toeic"));
    }

    @Test
    void 숫자가_아닌_성적과_없는_등급은_400_으로_답한다() throws Exception {
        mockMvc.perform(
                        post("/api/v1/matches")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                        {"toeic": "abc", "certificateIds": [], "targets": {}}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));
    }

    @Test
    void 검증하지_않은_공고는_목록과_매칭에_나오지_않는다() throws Exception {
        savePublished("2");
        postingRepository.findAll().forEach(posting -> {
            ReflectionTestUtils.setField(posting, "verified", false);
            postingRepository.save(posting);
        });

        mockMvc.perform(get("/api/v1/postings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items").isEmpty());
    }

    /** 자격증 마스터와 공개된 공고를 저장하고 정보처리기사의 식별자 반환 */
    private Long savePublished(String noticeId) {
        Certificates certificates =
                new Certificates(List.of(certificateRepository.save(CertificateEntity.create("정보처리기사"))));
        PostingEntity posting =
                PostingEntity.create(noticeId, "한국가상발전", "신입직원 채용", Instant.parse("2026-12-01T00:00:00Z"));
        posting.applyParsed(
                new NoticeDetail(
                        "한국가상발전",
                        "신입직원 채용",
                        "26.12.01 ~ 26.12.15",
                        "https://example.com/notice.pdf",
                        "서울,울산",
                        "전기.전자,정보통신"),
                new ExtractedCriteria(PostingFixture.sampleStages(), PostingFixture.sampleCriteria()),
                certificates,
                Instant.parse("2026-12-01T01:00:00Z"));
        ReflectionTestUtils.setField(posting, "verified", true);
        postingRepository.save(posting);
        return certificates.idOf("정보처리기사");
    }
}
