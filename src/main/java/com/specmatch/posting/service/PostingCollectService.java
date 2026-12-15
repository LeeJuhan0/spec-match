package com.specmatch.posting.service;

import com.specmatch.posting.client.AlioClient;
import com.specmatch.posting.config.PostingProperties;
import com.specmatch.posting.domain.NoticeSummary;
import com.specmatch.posting.messaging.PostingQueuedEvent;
import com.specmatch.posting.repository.PostingIntake;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 잡알리오 신규 공고를 저장하고 파싱 요청을 아웃박스에 기록 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostingCollectService {

    private final PostingIntake postingIntake;
    private final AlioClient alioClient;
    private final ApplicationEventPublisher eventPublisher;
    private final PostingProperties properties;
    private final Clock clock;

    /** 오늘 등록된 공고 중 처음 보는 것만 상한까지 저장, 큐 발행은 커밋 뒤에 한다 */
    @Transactional
    public void collect() {
        Instant now = clock.instant();
        LocalDate today = LocalDate.now(clock);
        List<NoticeSummary> notices = properties.organizationTypes().stream()
                .flatMap(organizationType -> alioClient.fetchNotices(organizationType).stream())
                .filter(notice -> notice.registeredOn(today))
                .filter(notice -> !notice.titleMatches(properties.excludeTitlePattern()))
                .toList();

        int queued = 0;
        for (NoticeSummary notice : notices) {
            if (queued >= properties.maxPerRun()) {
                break;
            }
            if (!postingIntake.accept(notice, now)) {
                continue;
            }
            eventPublisher.publishEvent(new PostingQueuedEvent(notice.noticeId()));
            queued++;
        }
        log.info("공고 {}건 확인, {}건 적재", notices.size(), queued);
    }
}
