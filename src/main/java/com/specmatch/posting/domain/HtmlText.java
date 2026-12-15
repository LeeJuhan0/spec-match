package com.specmatch.posting.domain;

/** HTML 조각에서 글자만 남기는 변환 */
final class HtmlText {

    private HtmlText() {}

    /** 태그 제거, 기본 엔티티 복원, 공백 정리 */
    static String clean(String fragment) {
        return fragment.replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&amp;", "&")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
