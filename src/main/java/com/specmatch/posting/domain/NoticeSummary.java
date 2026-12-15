package com.specmatch.posting.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;

/** 잡알리오 목록의 공고 한 줄 */
public record NoticeSummary(
        String noticeId, String organization, String title, String organizationType, LocalDate registeredOn) {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy.MM.dd");
    private static final Pattern ROW = Pattern.compile(
            "<a href=\"/recruitview\\.do\\?idx=(\\d+)\"[^>]*>(.*?)</a>\\s*</td>\\s*<td>(.*?)</td>"
                    + "(?:(?!</tr>).)*?<td>(\\d{4}\\.\\d{2}\\.\\d{2})</td>",
            Pattern.DOTALL);

    /** 목록 페이지 HTML 에서 공고 줄 추출, 기관 유형은 조회 조건으로 받는다 */
    public static List<NoticeSummary> listFrom(String html, String organizationType) {
        return ROW.matcher(html)
                .results()
                .map(row -> new NoticeSummary(
                        row.group(1),
                        HtmlText.clean(row.group(3)),
                        HtmlText.clean(row.group(2)),
                        organizationType,
                        LocalDate.parse(row.group(4), DATE)))
                .toList();
    }

    /** 제목이 제외 패턴에 걸리는지 확인 */
    public boolean titleMatches(String pattern) {
        return Pattern.compile(pattern).matcher(title).find();
    }

    /** 그날 등록된 공고인지 확인 */
    public boolean registeredOn(LocalDate date) {
        return registeredOn.equals(date);
    }
}
