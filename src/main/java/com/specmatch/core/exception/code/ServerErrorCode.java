package com.specmatch.core.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 서버 쪽 원인의 에러 코드, 5xx 로 응답 */
@Getter
@RequiredArgsConstructor
public enum ServerErrorCode implements ErrorCode {
    INTERNAL_ERROR(ErrorType.INTERNAL, "서버에서 오류가 발생했습니다."),
    NOTICE_FORMAT_CHANGED(ErrorType.INTERNAL, "공고 페이지의 형식이 달라져 읽을 수 없습니다."),
    NOTICE_PDF_MISSING(ErrorType.INTERNAL, "공고문 PDF 가 첨부되어 있지 않습니다."),
    NOTICE_TEXT_UNREADABLE(ErrorType.INTERNAL, "공고문 PDF 에서 글자를 읽을 수 없습니다."),
    CRITERIA_EXTRACT_FAILED(ErrorType.INTERNAL, "공고문에서 정량 기준을 추출하지 못했습니다.");

    private final ErrorType type;
    private final String message;
}
