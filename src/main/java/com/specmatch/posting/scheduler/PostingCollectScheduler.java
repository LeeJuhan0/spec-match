package com.specmatch.posting.scheduler;

import com.specmatch.posting.service.PostingCollectService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 정해진 시각에 공고 수집 실행 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "specmatch.collect.enabled", havingValue = "true")
public class PostingCollectScheduler {

    private final PostingCollectService postingCollectService;

    /** 하루 세 번 신규 공고 수집 */
    @Scheduled(cron = "${specmatch.collect.cron}", zone = "Asia/Seoul")
    public void collect() {
        postingCollectService.collect();
    }
}
