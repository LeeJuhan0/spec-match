package com.specmatch.posting.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CriterionEntityTest {

    @Test
    void 비율_환산_기준은_만점_대비_성적만큼_점수를_준다() {
        CriterionEntity criterion = entityOf(CriterionFixture.linear("영어", CriterionTestEnum.TOEIC, 990, 30));

        assertThat(criterion.scoreOfValue(850).earned()).isCloseTo(25.76, within(0.005));
    }

    @Test
    void 만점_기준이_없는_비율_환산은_점수를_주지_않는다() {
        CriterionEntity criterion = entityOf(CriterionFixture.linear("영어", CriterionTestEnum.TOEIC, 0, 30));

        assertThat(criterion.scoreOfValue(850).earned()).isZero();
    }

    @Test
    void 최저_기준은_기준_이상일_때만_충족한다() {
        CriterionEntity criterion = entityOf(CriterionFixture.minimum(
                "어학", CriterionEntity.COMMON_TARGET, CriterionRoleEnum.REQUIREMENT, CriterionTestEnum.TOEIC, 700, 0));

        assertThat(criterion.scoreOfValue(700).satisfied()).isTrue();
        assertThat(criterion.scoreOfValue(699).satisfied()).isFalse();
    }

    @Test
    void 구간표는_넘긴_구간_중_가장_높은_점수를_준다() {
        CriterionEntity criterion = entityOf(CriterionFixture.table(
                "한국사", CriterionTestEnum.KOREAN_HISTORY, List.of(new ScoreStep(4, 1), new ScoreStep(6, 3)), 3));

        assertThat(criterion.scoreOfValue(6).earned()).isEqualTo(3);
        assertThat(criterion.scoreOfValue(5).earned()).isEqualTo(1);
        assertThat(criterion.scoreOfValue(3).satisfied()).isFalse();
    }

    @Test
    void 인정하는_자격증을_보유하면_가점을_준다() {
        CriterionEntity criterion = entityOf(CriterionFixture.holding("전산 자격증", "전산", List.of("정보처리기사"), 5));

        assertThat(criterion
                        .scoreOfHolding(Set.of(CertificateFixture.idOf("정보처리 기사")))
                        .earned())
                .isEqualTo(5);
        assertThat(criterion.scoreOfHolding(Set.of()).satisfied()).isFalse();
    }

    @Test
    void 자격증은_인정_개수_상한까지만_점수를_더한다() {
        CriterionEntity criterion =
                entityOf(CriterionFixture.holding("기술 자격증", "전기", List.of("전기기사", "전기공사기사", "소방설비기사"), 2, 2));

        assertThat(criterion.maxPoints()).isEqualTo(4);
        assertThat(criterion
                        .scoreOfHolding(Set.of(
                                CertificateFixture.idOf("전기기사"),
                                CertificateFixture.idOf("전기공사기사"),
                                CertificateFixture.idOf("소방설비기사")))
                        .earned())
                .isEqualTo(4);
        assertThat(criterion
                        .scoreOfHolding(Set.of(CertificateFixture.idOf("전기기사")))
                        .earned())
                .isEqualTo(2);
    }

    private CriterionEntity entityOf(ExtractedCriterion extracted) {
        return PostingFixture.parsed("1", List.of(extracted))
                .criteriaFor(extracted.target())
                .getFirst();
    }
}
