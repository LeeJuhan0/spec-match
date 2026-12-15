package com.specmatch.posting.domain;

import jakarta.persistence.Embeddable;

/** 구간 점수표의 한 줄, 기준 이상이면 받는 점수 */
@Embeddable
public record ScoreStep(double minimum, double points) {}
