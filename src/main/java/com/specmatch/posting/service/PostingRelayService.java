package com.specmatch.posting.service;

import com.specmatch.posting.messaging.PostingParseMessage;
import com.specmatch.posting.messaging.PostingParsePublisher;
import com.specmatch.posting.repository.PostingOutboxRepository;
import java.time.Clock;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 아웃박스의 파싱 요청을 큐로 발행 */
@Service
@RequiredArgsConstructor
public class PostingRelayService {

    private static final Duration RESEND_AFTER = Duration.ofSeconds(10);

    private final PostingOutboxRepository postingOutboxRepository;
    private final PostingParsePublisher postingParsePublisher;
    private final Clock clock;

    /** 발행에 성공하면 아웃박스 행 삭제, 커밋 뒤에 불리므로 새 트랜잭션을 연다 */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void relay(String noticeId) {
        postingParsePublisher.publish(new PostingParseMessage(noticeId));
        postingOutboxRepository.deleteByNoticeId(noticeId);
    }

    /** 10초 넘게 남은 행을 다시 발행, 수신 쪽이 멱등하므로 중복 발행을 허용한다 */
    @Transactional
    public void relayPending() {
        postingOutboxRepository
                .findAllByCreatedAtBeforeOrderByIdAsc(clock.instant().minus(RESEND_AFTER))
                .forEach(outbox -> {
                    postingParsePublisher.publish(new PostingParseMessage(outbox.getNoticeId()));
                    postingOutboxRepository.delete(outbox);
                });
    }
}
