package com.specmatch.match.domain;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** 공고 전체의 매칭 결과 묶음, 조건으로 거르고 정렬해 한 페이지를 자른다 */
public record MatchBoard(List<PostingMatch> all) {

    public static final int PAGE_SIZE = 20;

    private static final Comparator<PostingMatch> BY_PERCENT = Comparator.comparingDouble(
                    (PostingMatch match) -> match.scores().isEmpty() ? -1 : match.percent())
            .reversed();
    private static final Comparator<PostingMatch> BY_LATEST = Comparator.comparing(
                    (PostingMatch match) -> match.posting().getRegisteredOn(),
                    Comparator.nullsFirst(Comparator.<LocalDate>naturalOrder()))
            .reversed();
    private static final Comparator<PostingMatch> BY_NAME =
            Comparator.comparing(match -> match.posting().getOrganization());

    /** 지역, 직무, 금융 조건까지만 건 결과. 지원 자격별 건수를 세는 기준 */
    public List<PostingMatch> within(MatchCondition condition) {
        return all.stream().filter(condition::acceptsPosting).toList();
    }

    /** 모든 조건을 걸고 정렬한 결과 */
    public List<PostingMatch> filtered(MatchCondition condition) {
        return within(condition).stream()
                .filter(condition::acceptsEligibility)
                .sorted(comparatorOf(condition.sort()))
                .toList();
    }

    /** 정렬한 결과에서 0 부터 세는 페이지 하나 */
    public List<PostingMatch> page(MatchCondition condition, int page) {
        return filtered(condition).stream()
                .skip((long) Math.max(page, 0) * PAGE_SIZE)
                .limit(PAGE_SIZE)
                .toList();
    }

    /** 공고들에 나온 지역 이름, 가나다순 */
    public List<String> regions() {
        return all.stream()
                .flatMap(match -> match.posting().regionList().stream())
                .distinct()
                .sorted()
                .toList();
    }

    /** 공고들에 나온 직무 분류, 가나다순 */
    public List<String> jobFields() {
        return all.stream()
                .flatMap(match -> match.posting().jobFieldList().stream())
                .distinct()
                .sorted()
                .toList();
    }

    private static Comparator<PostingMatch> comparatorOf(MatchSortEnum sort) {
        return switch (sort) {
            case PERCENT -> BY_PERCENT.thenComparing(BY_NAME);
            case LATEST -> BY_LATEST.thenComparing(BY_NAME);
            case NAME -> BY_NAME;
        };
    }
}
