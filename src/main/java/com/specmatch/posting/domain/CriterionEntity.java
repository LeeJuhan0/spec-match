package com.specmatch.posting.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 공고의 정량 기준 하나, 성적이나 보유 자격증으로 점수 계산 */
@Entity
@Table(name = "criterion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CriterionEntity {

    public static final String COMMON_TARGET = "공통";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter(AccessLevel.NONE)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "posting_id")
    private PostingEntity posting;

    @Column(nullable = false, length = 200)
    private String label;

    @Column(name = "group_name", nullable = false, length = 200)
    private String group;

    @Column(nullable = false, length = 100)
    private String target;

    @Column(nullable = false, length = 100)
    private String stage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CriterionCategoryEnum category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CriterionRoleEnum role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CriterionTestEnum test;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CriterionRuleEnum rule;

    @Column(nullable = false)
    private double minimum;

    @Column(name = "full_score", nullable = false)
    private double full;

    @Column(nullable = false)
    private int maxCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CriterionCombineEnum combine;

    @Column(nullable = false)
    private double groupMax;

    @Column(nullable = false)
    private double points;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ScoreUnitEnum unit;

    @Column(nullable = false, columnDefinition = "text")
    private String quote;

    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "criterion_step", joinColumns = @JoinColumn(name = "criterion_id"))
    private final List<ScoreStep> steps = new ArrayList<>();

    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "criterion_certificate", joinColumns = @JoinColumn(name = "criterion_id"))
    @Column(name = "certificate_id", nullable = false)
    private final List<Long> certificateIds = new ArrayList<>();

    /** 추출한 값으로 공고의 기준 생성 */
    static CriterionEntity create(PostingEntity posting, ExtractedCriterion extracted, Certificates certificates) {
        CriterionEntity criterion = new CriterionEntity();
        criterion.posting = posting;
        criterion.label = extracted.label();
        criterion.group = extracted.group();
        criterion.target = extracted.target();
        criterion.stage = extracted.stage();
        criterion.category = extracted.category();
        criterion.role = extracted.role();
        criterion.test = extracted.test();
        criterion.rule = extracted.rule();
        criterion.minimum = extracted.minimum();
        criterion.full = extracted.full();
        criterion.maxCount = Math.max(1, extracted.maxCount());
        criterion.points = extracted.points();
        criterion.combine = extracted.combineOrBest();
        criterion.groupMax = extracted.groupMaxOrZero();
        criterion.unit = extracted.unit();
        criterion.quote = extracted.quote();
        criterion.steps.addAll(extracted.steps());
        criterion.certificateIds.addAll(
                extracted.names().stream().map(certificates::idOf).distinct().toList());
        return criterion;
    }

    /** 점수표와 인정 자격증을 미리 읽는다 */
    void load() {
        steps.size();
        certificateIds.size();
    }

    /** 공통 기준이거나 선택한 모집 분야의 기준인지 확인 */
    public boolean appliesTo(String selectedTarget) {
        return target.equals(COMMON_TARGET) || target.equals(selectedTarget);
    }

    /** 자격증 보유로 판단하는 기준인지 확인 */
    public boolean requiresHolding() {
        return rule == CriterionRuleEnum.HOLDING;
    }

    /** 인정하는 자격증의 식별자 */
    public List<Long> certificateIds() {
        return List.copyOf(certificateIds);
    }

    /** 받을 수 있는 최대 점수, 자격증은 인정 개수 상한까지 더한다 */
    public double maxPoints() {
        if (requiresHolding()) {
            return maxCount * points;
        }
        return points;
    }

    /** 보유한 자격증 식별자로 점수 계산, 인정 개수 상한까지 한 개당 점수를 더한다 */
    public CriterionScore scoreOfHolding(Set<Long> ownedIds) {
        long held = certificateIds.stream().filter(ownedIds::contains).count();
        return new CriterionScore(held > 0, Math.min(held, maxCount) * points);
    }

    /** 통일 척도의 성적 값으로 점수 계산 */
    public CriterionScore scoreOfValue(double value) {
        return switch (rule) {
            case MINIMUM -> new CriterionScore(value >= minimum, value >= minimum ? points : 0);
            case LINEAR -> scoreOfRatio(value);
            case TABLE -> scoreOfSteps(value);
            case HOLDING -> CriterionScore.unsatisfied();
        };
    }

    private CriterionScore scoreOfRatio(double value) {
        if (full <= 0) {
            return CriterionScore.unsatisfied();
        }
        return new CriterionScore(value > 0, Math.min(value, full) / full * points);
    }

    private CriterionScore scoreOfSteps(double value) {
        return steps.stream()
                .filter(step -> value >= step.minimum())
                .max(Comparator.comparingDouble(ScoreStep::points))
                .map(step -> new CriterionScore(true, step.points()))
                .orElseGet(CriterionScore::unsatisfied);
    }
}
