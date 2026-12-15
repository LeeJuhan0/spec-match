package com.specmatch.match.repository;

import com.specmatch.core.exception.ClientErrorException;
import com.specmatch.core.exception.code.ClientErrorCode;
import com.specmatch.match.domain.MatchJobEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchJobRepository extends JpaRepository<MatchJobEntity, String> {

    /** 작업 조회, 없으면 예외 */
    default MatchJobEntity get(String id) {
        return findById(id).orElseThrow(() -> new ClientErrorException(ClientErrorCode.MATCH_JOB_NOT_FOUND));
    }
}
