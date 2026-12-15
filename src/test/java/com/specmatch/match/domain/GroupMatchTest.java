package com.specmatch.match.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.specmatch.posting.domain.CertificateFixture;
import com.specmatch.posting.domain.CriterionEntity;
import com.specmatch.posting.domain.CriterionFixture;
import com.specmatch.posting.domain.ExtractedCriterion;
import com.specmatch.posting.domain.PostingEntity;
import com.specmatch.posting.domain.PostingFixture;
import java.util.List;
import org.junit.jupiter.api.Test;

class GroupMatchTest {

    private static final List<ExtractedCriterion> TIERS = List.of(
            CriterionFixture.tier("자격사항", List.of("공인회계사", "기술사"), 10, 20),
            CriterionFixture.tier("자격사항", List.of("ADP", "SQLP"), 5, 20),
            CriterionFixture.tier("자격사항", List.of("ADsP", "SQLD", "컴퓨터활용능력 1급"), 1, 20));

    private final PostingEntity posting = PostingFixture.parsed("1", TIERS);

    @Test
    void 등급별_자격증_점수는_더하고_만점은_묶음_상한이다() {
        GroupMatch group = scoreOf("SQLP", "SQLD");

        assertThat(group.earned()).isEqualTo(6);
        assertThat(group.max()).isEqualTo(20);
    }

    @Test
    void 더한_점수가_묶음_상한을_넘으면_상한까지만_인정한다() {
        PostingEntity many = PostingFixture.parsed(
                "2",
                List.of(
                        CriterionFixture.tier("자격사항", List.of("공인회계사"), 10, 20),
                        CriterionFixture.tier("자격사항", List.of("변리사"), 7, 20),
                        CriterionFixture.tier("자격사항", List.of("ADP"), 5, 20)));
        ApplicantSpec spec = ApplicantSpec.of(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(
                        CertificateFixture.idOf("공인회계사"),
                        CertificateFixture.idOf("변리사"),
                        CertificateFixture.idOf("ADP")));

        GroupMatch group = PostingMatch.of(many, spec, CriterionEntity.COMMON_TARGET)
                .scores()
                .getFirst();

        assertThat(group.earned()).isEqualTo(20);
    }

    @Test
    void 자격증이_없으면_0점이고_만점은_그대로_20점이다() {
        GroupMatch group = scoreOf();

        assertThat(group.earned()).isZero();
        assertThat(group.max()).isEqualTo(20);
    }

    private GroupMatch scoreOf(String... names) {
        ApplicantSpec spec = ApplicantSpec.of(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(names).stream().map(CertificateFixture::idOf).toList());
        return PostingMatch.of(posting, spec, CriterionEntity.COMMON_TARGET)
                .scores()
                .getFirst();
    }
}
