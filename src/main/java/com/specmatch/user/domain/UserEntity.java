package com.specmatch.user.domain;

import com.specmatch.core.domain.AggregateRoot;
import com.specmatch.match.domain.ApplicantSpec;
import com.specmatch.match.domain.DegreeEnum;
import com.specmatch.match.domain.OpicGradeEnum;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.SecondaryTable;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 구글 계정으로 로그인한 사용자와 저장한 스펙, 이메일은 저장하지 않는다 */
@Entity
@Table(name = "users")
@SecondaryTable(name = "user_spec", pkJoinColumns = @PrimaryKeyJoinColumn(name = "user_id"))
@AggregateRoot
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserEntity {

    private static final String SPEC = "user_spec";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String googleSubject;

    @Column(nullable = false, length = 100)
    private String displayName;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(table = SPEC)
    private Integer toeic;

    @Column(table = SPEC)
    private Integer toeicSpeaking;

    @Column(table = SPEC)
    private Integer teps;

    @Column(table = SPEC)
    private Integer toefl;

    @Enumerated(EnumType.STRING)
    @Column(table = SPEC, length = 10)
    private OpicGradeEnum opic;

    @Column(table = SPEC)
    private Integer koreanHistoryGrade;

    @Enumerated(EnumType.STRING)
    @Column(table = SPEC, length = 20)
    private DegreeEnum degree;

    @Column(table = SPEC, name = "updated_at", nullable = false)
    private Instant specUpdatedAt;

    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "user_certificate", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "certificate_id", nullable = false)
    private final List<Long> certificateIds = new ArrayList<>();

    /** 첫 로그인 때 빈 스펙으로 생성 */
    public static UserEntity create(String googleSubject, String displayName, Instant now) {
        UserEntity user = new UserEntity();
        user.googleSubject = googleSubject;
        user.displayName = displayName;
        user.createdAt = now;
        user.specUpdatedAt = now;
        return user;
    }

    /** 범위를 검사한 뒤 스펙 전체를 바꾼다 */
    public void updateSpec(
            Integer toeic,
            Integer toeicSpeaking,
            Integer teps,
            Integer toefl,
            OpicGradeEnum opic,
            Integer koreanHistoryGrade,
            DegreeEnum degree,
            List<Long> certificateIds,
            Instant now) {
        ApplicantSpec.of(toeic, toeicSpeaking, teps, toefl, opic, koreanHistoryGrade, degree, certificateIds);
        this.toeic = toeic;
        this.toeicSpeaking = toeicSpeaking;
        this.teps = teps;
        this.toefl = toefl;
        this.opic = opic;
        this.koreanHistoryGrade = koreanHistoryGrade;
        this.degree = degree;
        this.specUpdatedAt = now;
        this.certificateIds.clear();
        this.certificateIds.addAll(certificateIds.stream().distinct().toList());
    }

    /** 보유 자격증의 식별자 */
    public List<Long> certificateIds() {
        return List.copyOf(certificateIds);
    }
}
