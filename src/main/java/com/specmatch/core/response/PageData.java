package com.specmatch.core.response;

import java.util.List;

/** 오프셋 페이지 응답 데이터, 항목과 전체 건수 */
public record PageData<T>(List<T> items, int page, int size, long totalElements, int totalPages) {

    /** 한 페이지의 항목과 전체 건수로 생성, page 는 0 부터 */
    public static <T> PageData<T> of(List<T> items, int page, int size, long totalElements) {
        return new PageData<>(items, page, size, totalElements, (int) Math.ceil((double) totalElements / size));
    }
}
