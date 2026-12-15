package com.specmatch.posting.service;

import com.specmatch.posting.domain.Postings;
import com.specmatch.posting.dto.response.PostingResponse;
import com.specmatch.posting.repository.PostingRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 공개된 공고 조회 */
@Service
@RequiredArgsConstructor
public class PostingQueryService {

    private final PostingRepository postingRepository;

    /** 검증이 끝난 공고 목록 */
    @Transactional(readOnly = true)
    public List<PostingResponse> getPostings() {
        return new Postings(postingRepository.findAllPublished())
                .latestPerOrganization().stream().map(PostingResponse::from).toList();
    }
}
