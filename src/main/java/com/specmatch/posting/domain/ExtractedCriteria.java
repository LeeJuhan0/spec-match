package com.specmatch.posting.domain;

import java.util.List;

/** 공고문 한 건에서 추출한 전형 단계와 정량 기준 */
public record ExtractedCriteria(List<ExtractedStage> stages, List<ExtractedCriterion> criteria) {}
