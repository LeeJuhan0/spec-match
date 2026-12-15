package com.specmatch.user.repository;

import com.specmatch.core.exception.ClientErrorException;
import com.specmatch.core.exception.code.ClientErrorCode;
import com.specmatch.user.domain.UserEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByGoogleSubject(String googleSubject);

    /** 구글 계정 식별자로 조회, 없으면 예외 */
    default UserEntity getByGoogleSubject(String googleSubject) {
        return findByGoogleSubject(googleSubject)
                .orElseThrow(() -> new ClientErrorException(ClientErrorCode.USER_NOT_FOUND));
    }
}
