package com.specmatch.posting.scheduler;

import com.specmatch.posting.service.PostingRelayService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 보내지 못한 파싱 요청을 주기적으로 재전송 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "specmatch.collect.enabled", havingValue = "true")
public class PostingOutboxScheduler {

    private final PostingRelayService postingRelayService;

    /** 1분마다 아웃박스에 남은 행 재전송 */
    @Scheduled(fixedDelay = 60_000)
    public void relayPending() {
        postingRelayService.relayPending();
    }
}
