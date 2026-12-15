package com.specmatch.posting.messaging;

import com.specmatch.posting.service.PostingRelayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** 수집 트랜잭션이 커밋된 뒤 파싱 요청을 큐로 전달 */
@Component
@RequiredArgsConstructor
public class PostingOutboxRelay {

    private final PostingRelayService postingRelayService;

    /** 커밋 직후 발행, 실패하면 아웃박스에 남아 주기 재전송이 처리한다 */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onQueued(PostingQueuedEvent event) {
        postingRelayService.relay(event.noticeId());
    }
}
