package com.specmatch.posting.client;

import com.specmatch.posting.domain.NoticeDetail;
import com.specmatch.posting.domain.NoticeSummary;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** 잡알리오 목록, 상세, 첨부 파일 조회 */
@Component
public class AlioClient {

    private static final String LIST_URL = "https://job.alio.go.kr/recruit.do"
            + "?org_type={organizationType}&work_type=R1010&career=R2010&pageSet=50&ing=2&ing=3";
    private static final String DETAIL_URL = "https://job.alio.go.kr/recruitview.do?idx={noticeId}";

    private final RestClient restClient = RestClient.builder()
            .defaultHeader(HttpHeaders.USER_AGENT, "Mozilla/5.0")
            .build();

    /** 기관 유형의 정규직 신입 공고 목록, 최근 50건 */
    public List<NoticeSummary> fetchNotices(String organizationType) {
        return NoticeSummary.listFrom(text(restClient.get().uri(LIST_URL, organizationType)), organizationType);
    }

    /** 공고 상세 정보와 공고문 PDF 주소 */
    public NoticeDetail fetchDetail(String noticeId) {
        return NoticeDetail.from(text(restClient.get().uri(DETAIL_URL, noticeId)));
    }

    /** 첨부 파일 내려받기 */
    public byte[] download(String url) {
        return restClient.get().uri(url).retrieve().body(byte[].class);
    }

    private String text(RestClient.RequestHeadersSpec<?> request) {
        return new String(request.retrieve().body(byte[].class), StandardCharsets.UTF_8);
    }
}
