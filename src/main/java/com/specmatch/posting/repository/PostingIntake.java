package com.specmatch.posting.repository;

import com.specmatch.posting.domain.NoticeSummary;
import com.specmatch.posting.domain.PostingOutboxEntity;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** 새 공고 저장과 파싱 요청 기록을 한 트랜잭션에서 함께 쓴다 */
@Repository
@RequiredArgsConstructor
public class PostingIntake {

    private final PostingRepository postingRepository;
    private final PostingOutboxRepository postingOutboxRepository;

    /** 처음 보는 공고면 저장하고 아웃박스에 기록, 이미 있으면 아무것도 하지 않는다 */
    public boolean accept(NoticeSummary notice, Instant now) {
        if (postingRepository.insertIfNew(
                        notice.noticeId(),
                        notice.organization(),
                        notice.title(),
                        now,
                        notice.organizationType(),
                        notice.registeredOn())
                == 0) {
            return false;
        }
        postingOutboxRepository.save(PostingOutboxEntity.create(notice.noticeId(), now));
        return true;
    }
}
