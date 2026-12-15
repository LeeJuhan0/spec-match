package com.specmatch.match.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.specmatch.posting.domain.CertificateFixture;
import com.specmatch.posting.domain.CriterionEntity;
import com.specmatch.posting.domain.ExtractedCriteria;
import com.specmatch.posting.domain.NoticeDetail;
import com.specmatch.posting.domain.PostingEntity;
import com.specmatch.posting.domain.PostingFixture;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MatchBoardTest {

    private static final ApplicantSpec SPEC = ApplicantSpec.of(850, null, null, null, null, null, null, List.of());

    @Test
    void 한_페이지는_20건이고_다음_페이지에_나머지가_나온다() {
        MatchBoard board = new MatchBoard(IntStream.rangeClosed(1, 45)
                .mapToObj(index -> match("기관" + index, "서울", index))
                .toList());
        MatchCondition condition = condition(MatchEligibilityEnum.ALL, false, "", MatchSortEnum.NAME);

        assertThat(board.page(condition, 0)).hasSize(20);
        assertThat(board.page(condition, 2)).hasSize(5);
        assertThat(board.page(condition, 3)).isEmpty();
    }

    @Test
    void 금융과_지역_조건으로_거르고_최근_등록_순으로_정렬한다() {
        MatchBoard board =
                new MatchBoard(List.of(match("가상은행", "서울", 1), match("가상발전", "울산", 2), match("가상보증기금", "서울", 3)));

        assertThat(board.filtered(condition(MatchEligibilityEnum.ALL, true, "서울", MatchSortEnum.LATEST)))
                .extracting(match -> match.posting().getOrganization())
                .containsExactly("가상보증기금", "가상은행");
        assertThat(board.regions()).containsExactly("서울", "울산");
    }

    @Test
    void 지원_자격별_건수는_지역과_금융_조건_안에서_센다() {
        MatchBoard board = new MatchBoard(List.of(match("가상은행", "서울", 1), match("가상발전", "울산", 2)));
        MatchCondition condition = condition(MatchEligibilityEnum.INELIGIBLE, false, "서울", MatchSortEnum.NAME);

        assertThat(board.within(condition)).hasSize(1);
        assertThat(board.filtered(condition)).isEmpty();
    }

    private static MatchCondition condition(
            MatchEligibilityEnum eligibility, boolean financial, String region, MatchSortEnum sort) {
        return new MatchCondition(eligibility, financial, region, "", sort);
    }

    private static PostingMatch match(String organization, String region, int day) {
        PostingEntity posting =
                PostingEntity.create(String.valueOf(day), organization, "채용", Instant.parse("2026-12-01T00:00:00Z"));
        posting.describe("A2001", LocalDate.of(2026, 11, day % 28 + 1));
        posting.applyParsed(
                new NoticeDetail(organization, "채용", "", "", region, "정보통신"),
                new ExtractedCriteria(PostingFixture.sampleStages(), PostingFixture.sampleCriteria()),
                CertificateFixture.of(PostingFixture.sampleCriteria()),
                Instant.parse("2026-12-01T01:00:00Z"));
        return PostingMatch.of(posting, SPEC, CriterionEntity.COMMON_TARGET);
    }
}
