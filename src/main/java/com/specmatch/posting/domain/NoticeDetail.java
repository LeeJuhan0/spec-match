package com.specmatch.posting.domain;

import com.specmatch.core.exception.ServerErrorException;
import com.specmatch.core.exception.code.ServerErrorCode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 잡알리오 상세 페이지의 공고 정보와 공고문 PDF 주소 */
public record NoticeDetail(
        String organization, String title, String period, String pdfUrl, String regions, String jobFields) {

    private static final String DOWNLOAD_URL = "https://www.alio.go.kr/download/download.json?fileNo=";
    private static final Pattern ORGANIZATION = Pattern.compile("topInfo\">\\s*<h2>(.*?)</h2>", Pattern.DOTALL);
    private static final Pattern TITLE = Pattern.compile("class=\"titleH2\" title=\"(.*?)\"", Pattern.DOTALL);
    private static final Pattern PERIOD = Pattern.compile("채용기간</th>\\s*<td>(.*?)</td>", Pattern.DOTALL);
    private static final Pattern REGIONS = Pattern.compile("근무지</th>\\s*<td[^>]*>(.*?)</td>", Pattern.DOTALL);
    private static final Pattern JOB_FIELDS =
            Pattern.compile("표준직무\\(NCS\\)</th>\\s*<td[^>]*>(.*?)</td>", Pattern.DOTALL);
    private static final Pattern NOTICE_FILE =
            Pattern.compile("<th>공고문</th>.*?fileNo=(\\d+)\"[^>]*>(.*?)</a>", Pattern.DOTALL);

    /** 상세 페이지 HTML 에서 공고 정보 추출 */
    public static NoticeDetail from(String html) {
        Matcher file = NOTICE_FILE.matcher(html);
        if (!file.find() || !HtmlText.clean(file.group(2)).toLowerCase().endsWith(".pdf")) {
            throw new ServerErrorException(ServerErrorCode.NOTICE_PDF_MISSING);
        }
        return new NoticeDetail(
                first(ORGANIZATION, html),
                first(TITLE, html),
                first(PERIOD, html),
                DOWNLOAD_URL + file.group(1),
                optional(REGIONS, html),
                optional(JOB_FIELDS, html));
    }

    private static String first(Pattern pattern, String html) {
        Matcher matcher = pattern.matcher(html);
        if (!matcher.find()) {
            throw new ServerErrorException(ServerErrorCode.NOTICE_FORMAT_CHANGED);
        }
        return HtmlText.clean(matcher.group(1));
    }

    private static String optional(Pattern pattern, String html) {
        Matcher matcher = pattern.matcher(html);
        if (!matcher.find()) {
            return "";
        }
        return HtmlText.clean(matcher.group(1));
    }
}
