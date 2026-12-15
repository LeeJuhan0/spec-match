package com.specmatch.core.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 요청이나 현재 상태가 원인인 에러 코드, 4xx 로 응답 */
@Getter
@RequiredArgsConstructor
public enum ClientErrorCode implements ErrorCode {
    VALIDATION_FAILED(ErrorType.INVALID_INPUT, "요청 값이 올바르지 않습니다."),
    INVALID_SCORE(ErrorType.INVALID_INPUT, "성적이 입력할 수 있는 범위를 벗어났습니다."),
    INQUIRY_TOO_LONG(ErrorType.INVALID_INPUT, "문의는 2000자, 연락처는 200자까지 적을 수 있습니다."),

    NOT_FOUND(ErrorType.NOT_FOUND, "경로를 찾을 수 없습니다."),
    POSTING_NOT_FOUND(ErrorType.NOT_FOUND, "공고를 찾을 수 없습니다."),
    MATCH_JOB_NOT_FOUND(ErrorType.NOT_FOUND, "매칭 작업을 찾을 수 없습니다."),
    USER_NOT_FOUND(ErrorType.NOT_FOUND, "사용자를 찾을 수 없습니다.");

    private final ErrorType type;
    private final String message;
}
