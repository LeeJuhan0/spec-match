package com.specmatch.posting.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.specmatch.posting.client.AlioClient;
import com.specmatch.posting.domain.NoticeSummary;
import com.specmatch.posting.messaging.PostingParsePublisher;
import com.specmatch.posting.repository.PostingOutboxRepository;
import com.specmatch.support.IntegrationTestSupport;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpIOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class PostingCollectServiceIntegrationTest extends IntegrationTestSupport {

    @Autowired
    private PostingCollectService postingCollectService;

    @Autowired
    private PostingRelayService postingRelayService;

    @Autowired
    private Clock clock;

    @Autowired
    private PostingOutboxRepository postingOutboxRepository;

    @MockitoBean
    private AlioClient alioClient;

    @MockitoBean
    private PostingParsePublisher postingParsePublisher;

    @BeforeEach
    void resetOutbox() {
        postingOutboxRepository.deleteAll();
    }

    @Test
    void 발행에_성공하면_아웃박스가_비고_같은_공고는_다시_적재하지_않는다() {
        givenNotices(3);

        postingCollectService.collect();
        postingCollectService.collect();

        assertThat(postingRepository.count()).isEqualTo(3);
        assertThat(postingOutboxRepository.count()).isZero();
        verify(postingParsePublisher, times(3)).publish(any());
    }

    @Test
    void 큐가_내려가_발행에_실패해도_공고와_요청이_남고_재전송으로_모두_전달된다() throws InterruptedException {
        givenNotices(10);
        willThrow(new AmqpIOException(new java.io.IOException("연결 끊김")))
                .given(postingParsePublisher)
                .publish(any());

        postingCollectService.collect();

        assertThat(postingRepository.count()).isEqualTo(10);
        assertThat(postingOutboxRepository.count()).isEqualTo(10);

        willDoNothing().given(postingParsePublisher).publish(any());
        Thread.sleep(50);
        postingOutboxRepository.findAll().forEach(outbox -> postingRelayService.relay(outbox.getNoticeId()));

        assertThat(postingOutboxRepository.count()).isZero();
    }

    private void givenNotices(int count) {
        List<NoticeSummary> notices = IntStream.rangeClosed(1, count)
                .mapToObj(index ->
                        new NoticeSummary("9000" + index, "한국가상발전", "신입직원 채용 " + index, "A2001", LocalDate.now(clock)))
                .toList();
        given(alioClient.fetchNotices(anyString())).willReturn(List.of());
        given(alioClient.fetchNotices("A2001")).willReturn(notices);
    }
}
