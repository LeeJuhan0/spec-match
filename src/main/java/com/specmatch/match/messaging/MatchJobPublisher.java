package com.specmatch.match.messaging;

import com.specmatch.core.messaging.RabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/** 매칭 작업 발행 */
@Component
@RequiredArgsConstructor
public class MatchJobPublisher {

    private final RabbitTemplate rabbitTemplate;

    /** 매칭 큐로 메시지 발행 */
    public void publish(MatchJobMessage message) {
        rabbitTemplate.convertAndSend(RabbitConfig.MATCH_JOB_QUEUE, message);
    }
}
