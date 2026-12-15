package com.specmatch.posting.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 공고의 전형 단계 하나, 만점과 선발 방식과 다음 전형에 미치는 영향 */
@Entity
@Table(name = "posting_stage")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostingStageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter(AccessLevel.NONE)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "posting_id")
    private PostingEntity posting;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "stage_order", nullable = false)
    private int order;

    @Column(nullable = false)
    private double totalScore;

    @Column(nullable = false, columnDefinition = "text")
    private String selection;

    @Column(nullable = false, columnDefinition = "text")
    private String carryOver;

    static PostingStageEntity create(PostingEntity posting, ExtractedStage extracted) {
        PostingStageEntity stage = new PostingStageEntity();
        stage.posting = posting;
        stage.name = extracted.name();
        stage.order = extracted.order();
        stage.totalScore = extracted.totalScore();
        stage.selection = extracted.selection();
        stage.carryOver = extracted.carryOver();
        return stage;
    }
}
