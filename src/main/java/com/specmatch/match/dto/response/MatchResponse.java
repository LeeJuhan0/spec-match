package com.specmatch.match.dto.response;

import com.specmatch.match.domain.CriterionMatch;
import com.specmatch.match.domain.GroupMatch;
import com.specmatch.match.domain.PostingMatch;
import com.specmatch.match.domain.StageMatch;
import com.specmatch.posting.domain.CertificateEntity;
import com.specmatch.posting.domain.Certificates;
import com.specmatch.posting.domain.CriterionCategoryEnum;
import com.specmatch.posting.domain.CriterionCombineEnum;
import com.specmatch.posting.domain.CriterionRoleEnum;
import com.specmatch.posting.domain.CriterionRuleEnum;
import com.specmatch.posting.domain.CriterionTestEnum;
import com.specmatch.posting.domain.ScoreUnitEnum;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** 공고 한 건의 매칭 결과, 정량 평가 항목이 없으면 percent 는 없다 */
public record MatchResponse(
        String noticeId,
        String organization,
        String title,
        String period,
        String noticeUrl,
        String pdfUrl,
        String organizationType,
        boolean financial,
        List<String> regions,
        List<String> jobFields,
        LocalDate registeredOn,
        List<String> targets,
        String target,
        boolean eligible,
        Double percent,
        List<Stage> stages,
        List<Group> requirements,
        List<Group> scores) {

    /** 전형 단계의 만점, 선발 방식, 다음 전형에 미치는 영향과 정량 항목 점수 */
    public record Stage(
            String name, double totalScore, String selection, String carryOver, double earned, double max) {}

    /** 하나만 충족하면 되는 기준 묶음, 내 점수와 만점 */
    public record Group(
            String label,
            String stage,
            CriterionCategoryEnum category,
            CriterionRoleEnum role,
            ScoreUnitEnum unit,
            CriterionCombineEnum combine,
            boolean satisfied,
            double earned,
            double max,
            List<Item> items) {}

    /** 기준 하나, 인정하는 자격증과 그중 보유한 것, 근거 문장 */
    public record Item(
            String label,
            CriterionTestEnum test,
            CriterionRuleEnum rule,
            boolean entered,
            boolean satisfied,
            double earned,
            double points,
            double minimum,
            double full,
            int maxCount,
            List<String> certificates,
            List<String> ownedCertificates,
            String quote) {}

    public static MatchResponse of(PostingMatch match, List<CertificateEntity> allCertificates, Set<Long> ownedIds) {
        Certificates certificates = new Certificates(allCertificates);
        return new MatchResponse(
                match.posting().getNoticeId(),
                match.posting().getOrganization(),
                match.posting().getTitle(),
                match.posting().getPeriod(),
                match.posting().noticeUrl(),
                match.posting().getPdfUrl(),
                match.posting().getOrganizationType(),
                match.posting().isFinancial(),
                match.posting().regionList(),
                match.posting().jobFieldList(),
                match.posting().getRegisteredOn(),
                match.posting().targets(),
                match.target(),
                match.isEligible(),
                match.scores().isEmpty() ? null : match.percent(),
                match.stages().stream().map(MatchResponse::toStage).toList(),
                match.requirements().stream()
                        .map(group -> toGroup(group, certificates, ownedIds))
                        .toList(),
                match.scores().stream()
                        .map(group -> toGroup(group, certificates, ownedIds))
                        .toList());
    }

    private static Stage toStage(StageMatch match) {
        return new Stage(
                match.stage().getName(),
                match.stage().getTotalScore(),
                match.stage().getSelection(),
                match.stage().getCarryOver(),
                round(match.earned()),
                match.max());
    }

    private static Group toGroup(GroupMatch group, Certificates certificates, Set<Long> ownedIds) {
        return new Group(
                group.first().getGroup(),
                group.first().getStage(),
                group.first().getCategory(),
                group.first().getRole(),
                group.first().getUnit(),
                group.first().getCombine(),
                group.satisfied(),
                round(group.earned()),
                group.max(),
                group.items().stream()
                        .map(item -> toItem(item, certificates, ownedIds))
                        .toList());
    }

    private static Item toItem(CriterionMatch match, Certificates certificates, Set<Long> ownedIds) {
        List<Long> accepted = match.criterion().certificateIds();
        return new Item(
                match.criterion().getLabel(),
                match.criterion().getTest(),
                match.criterion().getRule(),
                match.entered(),
                match.score().satisfied(),
                round(match.score().earned()),
                match.criterion().getPoints(),
                match.criterion().getMinimum(),
                match.criterion().getFull(),
                match.criterion().getMaxCount(),
                certificates.namesOf(accepted),
                certificates.namesOf(
                        accepted.stream().filter(ownedIds::contains).toList()),
                match.criterion().getQuote());
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
