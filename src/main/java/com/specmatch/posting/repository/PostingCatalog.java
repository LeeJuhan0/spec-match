package com.specmatch.posting.repository;

import com.specmatch.posting.domain.PostingEntity;
import com.specmatch.posting.domain.Postings;
import com.specmatch.posting.domain.PublishedCatalog;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** 공개된 공고 전체를 메모리에 두고 60초마다 다시 읽는다. 매칭 요청마다 DB 를 읽지 않게 한다 */
@Repository
@RequiredArgsConstructor
public class PostingCatalog {

    private static final Duration TIME_TO_LIVE = Duration.ofSeconds(60);

    private final PostingRepository postingRepository;
    private final CertificateRepository certificateRepository;
    private final Clock clock;

    private volatile Snapshot snapshot;

    /** 읽어 둔 묶음 반환, 오래됐으면 다시 읽는다. 다시 읽을 때는 트랜잭션 안이어야 한다 */
    public PublishedCatalog get() {
        Snapshot current = snapshot;
        if (current != null && current.loadedAt().plus(TIME_TO_LIVE).isAfter(clock.instant())) {
            return current.catalog();
        }
        List<PostingEntity> postings = new Postings(postingRepository.findAllPublished()).latestPerOrganization();
        postings.forEach(PostingEntity::load);
        PublishedCatalog catalog = new PublishedCatalog(postings, certificateRepository.findAll());
        snapshot = new Snapshot(catalog, clock.instant());
        return catalog;
    }

    /** 공고가 바뀌었을 때 다음 요청에서 다시 읽게 한다 */
    public void evict() {
        snapshot = null;
    }

    private record Snapshot(PublishedCatalog catalog, Instant loadedAt) {}
}
