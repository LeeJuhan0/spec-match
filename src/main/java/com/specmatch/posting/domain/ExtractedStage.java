package com.specmatch.posting.domain;

/** 공고문에서 추출한 전형 단계 하나 */
public record ExtractedStage(String name, int order, double totalScore, String selection, String carryOver) {}
