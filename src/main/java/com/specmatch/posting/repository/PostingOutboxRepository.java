package com.specmatch.posting.repository;

import com.specmatch.posting.domain.PostingOutboxEntity;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostingOutboxRepository extends JpaRepository<PostingOutboxEntity, Long> {

    List<PostingOutboxEntity> findAllByCreatedAtBeforeOrderByIdAsc(Instant createdAt);

    void deleteByNoticeId(String noticeId);
}
