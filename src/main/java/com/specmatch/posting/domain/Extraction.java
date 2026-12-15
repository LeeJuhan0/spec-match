package com.specmatch.posting.domain;

/** 추출 한 번의 결과와 평가에 쓸 호출 기록 */
public record Extraction(
        ExtractedCriteria extracted,
        String model,
        String outputJson,
        long inputTokens,
        long outputTokens,
        long elapsedMillis) {}
