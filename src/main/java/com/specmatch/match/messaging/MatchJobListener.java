package com.specmatch.match.messaging;

import com.specmatch.core.messaging.RabbitConfig;
import com.specmatch.match.service.MatchJobSubmitService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 매칭 작업 수신 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "specmatch.worker.enabled", havingValue = "true")
public class MatchJobListener {

    private final MatchJobSubmitService matchJobSubmitService;

    /** 메시지 한 건을 받아 매칭 계산, 소비자 4개로 병렬 처리 */
    @RabbitListener(queues = RabbitConfig.MATCH_JOB_QUEUE, concurrency = "4")
    public void receive(MatchJobMessage message) {
        matchJobSubmitService.complete(message);
    }
}
