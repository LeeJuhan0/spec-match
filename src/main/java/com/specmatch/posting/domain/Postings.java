package com.specmatch.posting.domain;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 공고 묶음, 같은 기관의 공고는 가장 최근 것만 남긴다 */
public record Postings(List<PostingEntity> all) {

    /** 기관마다 공고 번호가 가장 큰 공고 하나, 최신순 */
    public List<PostingEntity> latestPerOrganization() {
        Map<String, PostingEntity> latest = new LinkedHashMap<>();
        all.stream()
                .sorted(Comparator.comparingLong(PostingEntity::noticeNumber).reversed())
                .forEach(posting -> latest.putIfAbsent(posting.getOrganization(), posting));
        return List.copyOf(latest.values());
    }
}
