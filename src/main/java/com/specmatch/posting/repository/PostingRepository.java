package com.specmatch.posting.repository;

import com.specmatch.core.exception.ClientErrorException;
import com.specmatch.core.exception.code.ClientErrorCode;
import com.specmatch.posting.domain.PostingEntity;
import com.specmatch.posting.domain.PostingStatusEnum;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostingRepository extends JpaRepository<PostingEntity, Long> {

    Optional<PostingEntity> findByNoticeId(String noticeId);

    List<PostingEntity> findAllByStatusAndVerifiedTrueOrderByNoticeIdDesc(PostingStatusEnum status);

    /** 공고 번호로 조회, 없으면 예외 */
    default PostingEntity getByNoticeId(String noticeId) {
        return findByNoticeId(noticeId).orElseThrow(() -> new ClientErrorException(ClientErrorCode.POSTING_NOT_FOUND));
    }

    /** 검증이 끝나 공개된 공고 */
    default List<PostingEntity> findAllPublished() {
        return findAllByStatusAndVerifiedTrueOrderByNoticeIdDesc(PostingStatusEnum.PARSED);
    }

    /** 처음 보는 공고만 저장, 같은 공고 번호가 있으면 0 을 돌려준다 */
    @Modifying
    @Query(
            nativeQuery = true,
            value = "insert into posting (notice_id, organization, title, status, verified, collected_at,"
                    + " organization_type, regions, job_fields, registered_on)"
                    + " values (:noticeId, :organization, :title, 'QUEUED', false, :collectedAt,"
                    + " :organizationType, '', '', :registeredOn)"
                    + " on conflict (notice_id) do nothing")
    int insertIfNew(
            @Param("noticeId") String noticeId,
            @Param("organization") String organization,
            @Param("title") String title,
            @Param("collectedAt") Instant collectedAt,
            @Param("organizationType") String organizationType,
            @Param("registeredOn") LocalDate registeredOn);
}
