package com.specmatch.posting.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.specmatch.core.exception.ServerErrorException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class NoticePageTest {

    private static final String LIST =
            """
            <td class="left">
            <a href="/recruitview.do?idx=307149" target="_blank"/>한국동서발전(주) 2027년 상반기 신입직원 선발</a>
            </td>
            <td>한국동서발전(주)</td>
            <td> 울산 외 6 </td>
            <td> 정규직 </td>
            <td>2026.11.17</td>
            """;

    private static final String DETAIL =
            """
            <div class="topInfo">
            <h2>한국동서발전(주)</h2>
            <p class="titleH2" title="한국동서발전(주) 2027년 상반기 신입직원 선발"> x </p>
            <th>채용기간</th> <td> 26.11.17 ~ 26.12.01 </td>
            <tr><th>공고문</th><td><p>
            <a href="https://www.alio.go.kr/download/download.json?fileNo=3088114"
             target="_blank">2027년도 상반기 신입직원 채용 공고문.pdf</a></p></td></tr>
            <tr><th>입사지원서</th><td><a href="https://www.alio.go.kr/download/download.json?fileNo=3088115" target="_blank">지원서.pdf</a>
            """;

    @Test
    void 목록_페이지에서_공고_번호와_기관과_제목을_읽는다() {
        assertThat(NoticeSummary.listFrom(LIST, "A2001"))
                .containsExactly(new NoticeSummary(
                        "307149", "한국동서발전(주)", "한국동서발전(주) 2027년 상반기 신입직원 선발", "A2001", LocalDate.of(2026, 11, 17)));
    }

    @Test
    void 상세_페이지에서_공고문_PDF_주소를_읽는다() {
        NoticeDetail detail = NoticeDetail.from(DETAIL);

        assertThat(detail.organization()).isEqualTo("한국동서발전(주)");
        assertThat(detail.period()).isEqualTo("26.11.17 ~ 26.12.01");
        assertThat(detail.pdfUrl()).endsWith("fileNo=3088114");
    }

    @Test
    void 공고문이_PDF_가_아니면_예외를_던진다() {
        assertThatThrownBy(() -> NoticeDetail.from(DETAIL.replace("공고문.pdf", "공고문.hwp")))
                .isInstanceOf(ServerErrorException.class);
    }
}
