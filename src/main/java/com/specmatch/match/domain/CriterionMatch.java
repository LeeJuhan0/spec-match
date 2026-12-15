package com.specmatch.match.domain;

import com.specmatch.posting.domain.CriterionEntity;
import com.specmatch.posting.domain.CriterionScore;

/** 기준 하나와 지원자의 입력 여부, 점수 */
public record CriterionMatch(CriterionEntity criterion, boolean entered, CriterionScore score) {}
