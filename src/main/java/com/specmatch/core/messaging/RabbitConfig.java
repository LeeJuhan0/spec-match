package com.specmatch.core.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 큐와 실패 큐 선언, 메시지 JSON 변환 */
@Configuration
public class RabbitConfig {

    public static final String POSTING_PARSE_QUEUE = "posting.parse";
    public static final String POSTING_PARSE_FAILED_QUEUE = "posting.parse.failed";
    public static final String MATCH_JOB_QUEUE = "match.job";

    /** 공고 파싱 큐, 재시도가 끝난 메시지는 실패 큐로 이동 */
    @Bean
    public Queue postingParseQueue() {
        return QueueBuilder.durable(POSTING_PARSE_QUEUE)
                .deadLetterExchange("")
                .deadLetterRoutingKey(POSTING_PARSE_FAILED_QUEUE)
                .build();
    }

    /** 공고 파싱 실패 큐 */
    @Bean
    public Queue postingParseFailedQueue() {
        return QueueBuilder.durable(POSTING_PARSE_FAILED_QUEUE).build();
    }

    /** 매칭 작업 큐 */
    @Bean
    public Queue matchJobQueue() {
        return QueueBuilder.durable(MATCH_JOB_QUEUE).build();
    }

    /** 메시지 record 를 JSON 으로 변환 */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
