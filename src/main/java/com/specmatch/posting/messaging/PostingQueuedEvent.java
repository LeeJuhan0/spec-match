package com.specmatch.posting.messaging;

/** 공고가 저장되고 파싱 요청이 아웃박스에 기록됨 */
public record PostingQueuedEvent(String noticeId) {}
