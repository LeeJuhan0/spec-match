package com.specmatch.posting.domain;

import com.specmatch.core.domain.AggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** AI 추출 한 번의 입력과 출력, 평가 스크립트가 읽고 점수를 채운다 */
@Entity
@Table(name = "extraction_log")
@AggregateRoot
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExtractionLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long postingId;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(nullable = false, columnDefinition = "text")
    private String noticeText;

    @Column(nullable = false, columnDefinition = "text")
    private String outputJson;

    @Column(nullable = false)
    private long inputTokens;

    @Column(nullable = false)
    private long outputTokens;

    @Column(nullable = false)
    private long elapsedMillis;

    private Double faithfulness;

    private Instant evaluatedAt;

    @Column(nullable = false)
    private Instant createdAt;

    /** 공고문 글자와 추출 결과로 기록 생성 */
    public static ExtractionLogEntity create(
            Long postingId, String noticeText, Extraction extraction, Instant createdAt) {
        ExtractionLogEntity log = new ExtractionLogEntity();
        log.postingId = postingId;
        log.model = extraction.model();
        log.noticeText = noticeText;
        log.outputJson = extraction.outputJson();
        log.inputTokens = extraction.inputTokens();
        log.outputTokens = extraction.outputTokens();
        log.elapsedMillis = extraction.elapsedMillis();
        log.createdAt = createdAt;
        return log;
    }
}
