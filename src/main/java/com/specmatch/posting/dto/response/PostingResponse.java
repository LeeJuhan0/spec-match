package com.specmatch.posting.dto.response;

import com.specmatch.posting.domain.PostingEntity;
import java.util.List;

/** 공고 한 건과 고를 수 있는 모집 분야 */
public record PostingResponse(
        String noticeId,
        String organization,
        String title,
        String period,
        String noticeUrl,
        String pdfUrl,
        List<String> targets) {

    public static PostingResponse from(PostingEntity posting) {
        return new PostingResponse(
                posting.getNoticeId(),
                posting.getOrganization(),
                posting.getTitle(),
                posting.getPeriod(),
                posting.noticeUrl(),
                posting.getPdfUrl(),
                posting.targets());
    }
}
