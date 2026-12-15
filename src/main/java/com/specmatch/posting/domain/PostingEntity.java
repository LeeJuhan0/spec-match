package com.specmatch.posting.domain;

import com.specmatch.core.domain.AggregateRoot;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 채용 공고 한 건, 추출한 정량 기준을 자식으로 가진다 */
@Entity
@Table(name = "posting")
@AggregateRoot
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostingEntity {

    private static final Pattern FINANCIAL = Pattern.compile("은행|금융|보증기금|주택도시보증|예금보험|무역보험|투자|자산관리|예탁|한국거래소");
    private static final String NOTICE_URL = "https://job.alio.go.kr/recruitview.do?idx=";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String noticeId;

    @Column(nullable = false, length = 100)
    private String organization;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(length = 50)
    private String period;

    @Column(length = 300)
    private String pdfUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PostingStatusEnum status;

    @Column(nullable = false)
    private boolean verified;

    @Column(nullable = false)
    private Instant collectedAt;

    private Instant parsedAt;

    @Column(nullable = false, length = 10)
    private String organizationType = "";

    @Column(nullable = false, length = 300)
    private String regions = "";

    @Column(nullable = false, length = 500)
    private String jobFields = "";

    private LocalDate registeredOn;

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "posting", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private final List<CriterionEntity> criteria = new ArrayList<>();

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "posting", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("order")
    private final List<PostingStageEntity> stages = new ArrayList<>();

    /** 파싱 대기 상태의 공고 생성 */
    public static PostingEntity create(String noticeId, String organization, String title, Instant collectedAt) {
        PostingEntity posting = new PostingEntity();
        posting.noticeId = noticeId;
        posting.organization = organization;
        posting.title = title;
        posting.status = PostingStatusEnum.QUEUED;
        posting.verified = false;
        posting.collectedAt = collectedAt;
        return posting;
    }

    /** 상세 정보와 추출한 전형 단계, 기준 반영. 검증 전 상태로 둔다 */
    public void applyParsed(
            NoticeDetail detail, ExtractedCriteria extracted, Certificates certificates, Instant parsedAt) {
        this.organization = detail.organization();
        this.title = detail.title();
        this.period = detail.period();
        this.pdfUrl = detail.pdfUrl();
        this.regions = detail.regions();
        this.jobFields = detail.jobFields();
        this.status = PostingStatusEnum.PARSED;
        this.verified = false;
        this.parsedAt = parsedAt;
        stages.clear();
        extracted.stages().forEach(stage -> stages.add(PostingStageEntity.create(this, stage)));
        criteria.clear();
        extracted.criteria().forEach(criterion -> criteria.add(CriterionEntity.create(this, criterion, certificates)));
    }

    /** 목록에서 알 수 있는 기관 유형과 등록일 기록 */
    public void describe(String organizationType, LocalDate registeredOn) {
        this.organizationType = organizationType;
        this.registeredOn = registeredOn;
    }

    /** 은행, 보증, 보험처럼 금융 업무를 하는 기관인지 이름으로 판단 */
    public boolean isFinancial() {
        return FINANCIAL.matcher(organization).find();
    }

    /** 근무지 목록 */
    public List<String> regionList() {
        return split(regions);
    }

    /** 표준직무 분류 목록 */
    public List<String> jobFieldList() {
        return split(jobFields);
    }

    private static List<String> split(String joined) {
        return Arrays.stream(joined.split(","))
                .map(String::strip)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    /** 트랜잭션 밖에서도 읽을 수 있게 전형과 기준, 기준의 점수표와 자격증을 미리 읽는다 */
    public void load() {
        stages.size();
        criteria.forEach(CriterionEntity::load);
    }

    /** 파싱이 끝났는지 확인 */
    public boolean isParsed() {
        return status == PostingStatusEnum.PARSED;
    }

    /** 최신 순서를 가리는 공고 번호 */
    public long noticeNumber() {
        return Long.parseLong(noticeId);
    }

    /** 전형 단계, 진행 순서대로 */
    public List<PostingStageEntity> stages() {
        return List.copyOf(stages);
    }

    /** 잡알리오 공고 주소 */
    public String noticeUrl() {
        return NOTICE_URL + noticeId;
    }

    /** 공통이 아닌 모집 분야 이름, 나온 순서대로 */
    public List<String> targets() {
        return criteria.stream()
                .map(CriterionEntity::getTarget)
                .filter(target -> !target.equals(CriterionEntity.COMMON_TARGET))
                .distinct()
                .toList();
    }

    /** 공통 기준과 선택한 모집 분야의 기준 */
    public List<CriterionEntity> criteriaFor(String target) {
        return criteria.stream()
                .filter(criterion -> criterion.appliesTo(target))
                .toList();
    }
}
