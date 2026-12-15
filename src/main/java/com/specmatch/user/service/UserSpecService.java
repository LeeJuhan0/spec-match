package com.specmatch.user.service;

import com.specmatch.user.domain.UserEntity;
import com.specmatch.user.dto.request.UserSpecRequest;
import com.specmatch.user.dto.response.UserResponse;
import com.specmatch.user.repository.UserRepository;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 로그인한 사용자의 등록과 스펙 저장 */
@Service
@RequiredArgsConstructor
public class UserSpecService {

    private final UserRepository userRepository;
    private final Clock clock;

    /** 내 정보 조회, 첫 로그인이면 빈 스펙으로 등록 */
    @Transactional
    public UserResponse getOrRegister(String googleSubject, String displayName) {
        UserEntity user = userRepository
                .findByGoogleSubject(googleSubject)
                .orElseGet(() -> userRepository.save(UserEntity.create(googleSubject, displayName, clock.instant())));
        return UserResponse.from(user);
    }

    /** 스펙 전체 교체 */
    @Transactional
    public UserResponse saveSpec(String googleSubject, UserSpecRequest request) {
        UserEntity user = userRepository.getByGoogleSubject(googleSubject);
        request.applyTo(user, clock.instant());
        return UserResponse.from(user);
    }
}
