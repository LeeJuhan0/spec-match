package com.specmatch.match.service;

import com.specmatch.match.dto.response.MatchJobResponse;
import com.specmatch.match.repository.MatchJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 매칭 작업 조회 */
@Service
@RequiredArgsConstructor
public class MatchJobQueryService {

    private final MatchJobRepository matchJobRepository;

    /** 작업의 상태와 끝난 결과 */
    @Transactional(readOnly = true)
    public MatchJobResponse getJob(String jobId) {
        return MatchJobResponse.from(matchJobRepository.get(jobId));
    }
}
