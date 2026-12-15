package com.specmatch.posting.domain;

import java.util.List;
import java.util.regex.Pattern;

/** 잡알리오 목록의 공고 한 줄 */
public record NoticeSummary(String noticeId, String organization, String title) {

    private static final Pattern ROW = Pattern.compile(
            "<a href=\"/recruitview\\.do\\?idx=(\\d+)\"[^>]*>(.*?)</a>\\s*</td>\\s*<td>(.*?)</td>", Pattern.DOTALL);

    /** 목록 페이지 HTML 에서 공고 줄 추출 */
    public static List<NoticeSummary> listFrom(String html) {
        return ROW.matcher(html)
                .results()
                .map(row -> new NoticeSummary(row.group(1), HtmlText.clean(row.group(3)), HtmlText.clean(row.group(2))))
                .toList();
    }

    /** 제목이 제외 패턴에 걸리는지 확인 */
    public boolean titleMatches(String pattern) {
        return Pattern.compile(pattern).matcher(title).find();
    }
}
