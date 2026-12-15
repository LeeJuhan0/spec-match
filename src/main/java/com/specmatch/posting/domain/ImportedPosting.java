package com.specmatch.posting.domain;

import java.time.LocalDate;

/** AI 호출 없이 미리 추출해 둔 공고 한 건, 가져오기의 입력 */
public record ImportedPosting(
        String noticeId,
        String organizationType,
        LocalDate registeredOn,
        NoticeDetail detail,
        String noticeText,
        String extractedJson,
        ExtractedCriteria extracted) {}
