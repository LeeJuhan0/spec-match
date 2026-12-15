package com.specmatch.posting.domain;

import java.time.Instant;
import java.util.List;

/** 파싱이 끝난 공고 픽스처 */
public final class PostingFixture {

    private PostingFixture() {}

    public static PostingEntity parsed(String noticeId, List<ExtractedCriterion> criteria) {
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
                new ExtractedCriteria(sampleStages(), criteria),
                CertificateFixture.of(criteria),
                Instant.parse("2026-12-01T01:00:00Z"));
        return posting;
    }

    /** 서류전형 100점, 필기전형에 반영하지 않는 20배수 선발 */
    public static List<ExtractedStage> sampleStages() {
        return List.of(new ExtractedStage(CriterionFixture.STAGE, 1, 100, "고득점자순 20배수 선발", "다음 전형에 반영하지 않음"));
    }

    /** 영어 환산 30점, 어학 지원 자격, 한국사 가점표, 전산 분야 자격증 가점 */
    public static List<ExtractedCriterion> sampleCriteria() {
        return List.of(
                CriterionFixture.linear("영어", CriterionTestEnum.TOEIC, 990, 30),
                CriterionFixture.minimum(
                        "어학 자격",
                        CriterionEntity.COMMON_TARGET,
                        CriterionRoleEnum.REQUIREMENT,
                        CriterionTestEnum.TOEIC,
                        700,
                        0),
                CriterionFixture.minimum(
                        "어학 자격",
                        CriterionEntity.COMMON_TARGET,
                        CriterionRoleEnum.REQUIREMENT,
                        CriterionTestEnum.OPIC,
                        5,
                        0),
                CriterionFixture.table(
                        "한국사", CriterionTestEnum.KOREAN_HISTORY, List.of(new ScoreStep(4, 1), new ScoreStep(6, 3)), 3),
                CriterionFixture.holding("전산 자격증", "전산", List.of("정보처리기사"), 5));
    }
}
