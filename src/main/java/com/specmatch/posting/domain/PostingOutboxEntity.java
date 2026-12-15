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

/** 아직 큐로 보내지 못한 파싱 요청, 발행에 성공하면 지운다 */
@Entity
@Table(name = "posting_outbox")
@AggregateRoot
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostingOutboxEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String noticeId;

    @Column(nullable = false)
    private Instant createdAt;

    public static PostingOutboxEntity create(String noticeId, Instant createdAt) {
        PostingOutboxEntity outbox = new PostingOutboxEntity();
        outbox.noticeId = noticeId;
        outbox.createdAt = createdAt;
        return outbox;
    }
}
