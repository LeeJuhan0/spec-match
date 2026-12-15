package com.specmatch.posting.messaging;

import com.specmatch.core.messaging.RabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/** 공고 파싱 요청 발행 */
@Component
@RequiredArgsConstructor
public class PostingParsePublisher {

    private final RabbitTemplate rabbitTemplate;

    /** 파싱 큐로 메시지 발행 */
    public void publish(PostingParseMessage message) {
        rabbitTemplate.convertAndSend(RabbitConfig.POSTING_PARSE_QUEUE, message);
    }
}
