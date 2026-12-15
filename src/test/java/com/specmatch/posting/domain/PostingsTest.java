package com.specmatch.posting.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class PostingsTest {

    @Test
    void 은행과_보증_기관은_금융_기관으로_보고_건강보험과_전력거래소는_아니다() {
        Instant now = Instant.parse("2026-12-01T00:00:00Z");

        assertThat(List.of("중소기업은행", "신용보증기금", "예금보험공사", "한국주택금융공사").stream()
                        .map(name -> PostingEntity.create("1", name, "채용", now).isFinancial()))
                .containsOnly(true);
        assertThat(List.of("국민건강보험공단", "한국전력거래소", "국민연금공단").stream()
                        .map(name -> PostingEntity.create("1", name, "채용", now).isFinancial()))
                .containsOnly(false);
    }

    @Test
    void 같은_기관의_공고는_공고_번호가_가장_큰_하나만_남긴다() {
        Instant now = Instant.parse("2026-12-01T00:00:00Z");
        Postings postings = new Postings(List.of(
                PostingEntity.create("100", "한국가상발전", "상반기 채용", now),
                PostingEntity.create("300", "한국가상발전", "하반기 채용", now),
                PostingEntity.create("200", "한국가상공단", "신입 채용", now)));

        assertThat(postings.latestPerOrganization())
                .extracting(PostingEntity::getNoticeId)
                .containsExactly("300", "200");
    }
}
