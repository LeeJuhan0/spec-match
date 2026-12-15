package com.specmatch.posting.messaging;

import com.specmatch.core.messaging.RabbitConfig;
import com.specmatch.posting.service.PostingParseService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 공고 파싱 요청 수신 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "specmatch.worker.enabled", havingValue = "true")
public class PostingParseListener {

    private final PostingParseService postingParseService;

    /** 메시지 한 건을 받아 파싱 실행 */
    @RabbitListener(queues = RabbitConfig.POSTING_PARSE_QUEUE)
    public void receive(PostingParseMessage message) {
        postingParseService.parse(message);
    }
}
