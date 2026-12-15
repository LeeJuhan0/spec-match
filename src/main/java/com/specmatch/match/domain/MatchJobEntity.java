package com.specmatch.match.domain;

import com.specmatch.core.domain.AggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 큐로 처리하는 매칭 작업, 입력한 스펙은 저장하지 않고 결과만 둔다 */
@Entity
@Table(name = "match_job")
@AggregateRoot
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MatchJobEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MatchJobStatusEnum status;

    @Column(columnDefinition = "text")
    private String resultJson;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant completedAt;

    /** 대기 상태의 작업 생성 */
    public static MatchJobEntity create(String id, Instant createdAt) {
        MatchJobEntity job = new MatchJobEntity();
        job.id = id;
        job.status = MatchJobStatusEnum.PENDING;
        job.createdAt = createdAt;
        return job;
    }

    /** 계산한 결과를 담고 완료 처리 */
    public void complete(String resultJson, Instant completedAt) {
        this.resultJson = resultJson;
        this.status = MatchJobStatusEnum.DONE;
        this.completedAt = completedAt;
    }
}
