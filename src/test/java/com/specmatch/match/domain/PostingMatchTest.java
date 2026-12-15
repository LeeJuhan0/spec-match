package com.specmatch.match.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.specmatch.core.exception.ClientErrorException;
import com.specmatch.posting.domain.CertificateFixture;
import com.specmatch.posting.domain.CriterionEntity;
import com.specmatch.posting.domain.PostingEntity;
import com.specmatch.posting.domain.PostingFixture;
import java.util.List;
import org.junit.jupiter.api.Test;

class PostingMatchTest {

    private final PostingEntity posting = PostingFixture.parsed("1", PostingFixture.sampleCriteria());

    @Test
    void 토익_850_한국사_2급_정보처리기사는_전산_분야에서_배점_35점_중_30점_76을_받아_87점_9퍼센트를_충족한다() {
        ApplicantSpec spec =
                ApplicantSpec.of(850, null, null, null, null, 2, null, List.of(CertificateFixture.idOf("정보처리 기사")));

        PostingMatch match = PostingMatch.of(posting, spec, "전산");

        assertThat(match.isEligible()).isTrue();
        assertThat(match.percent()).isEqualTo(87.9);
    }

    @Test
    void 어학_자격은_여러_시험_중_하나만_넘겨도_충족한다() {
        ApplicantSpec spec = ApplicantSpec.of(null, null, null, null, OpicGradeEnum.IM2, null, null, List.of());

        PostingMatch match = PostingMatch.of(posting, spec, "전산");

        assertThat(match.isEligible()).isTrue();
        assertThat(match.percent()).isZero();
    }

    @Test
    void 기준에_못_미치면_지원_자격_미충족이고_다른_분야의_가점은_빠진다() {
        ApplicantSpec spec =
                ApplicantSpec.of(650, null, null, null, null, null, null, List.of(CertificateFixture.idOf("정보처리기사")));

        PostingMatch match = PostingMatch.of(posting, spec, CriterionEntity.COMMON_TARGET);

        assertThat(match.isEligible()).isFalse();
        assertThat(match.scores()).hasSize(2);
    }

    @Test
    void 범위를_벗어난_성적은_거부한다() {
        assertThatThrownBy(() -> ApplicantSpec.of(1200, null, null, null, null, null, null, List.of()))
                .isInstanceOf(ClientErrorException.class);
        assertThatThrownBy(() -> ApplicantSpec.of(null, null, null, null, null, 7, null, List.of()))
                .isInstanceOf(ClientErrorException.class);
    }
}
