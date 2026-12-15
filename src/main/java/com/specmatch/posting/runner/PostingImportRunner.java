package com.specmatch.posting.runner;

import com.specmatch.posting.domain.ExtractedCriteria;
import com.specmatch.posting.domain.ImportedPosting;
import com.specmatch.posting.domain.NoticeDetail;
import com.specmatch.posting.service.PostingImportService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** 기동할 때 폴더의 공고 목록, 공고문 글자, 추출 결과를 읽어 저장 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "specmatch.import.dir")
public class PostingImportRunner implements ApplicationRunner {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    private final PostingImportService postingImportService;
    private final JsonMapper jsonMapper;

    private final Environment environment;

    /** notices.json 의 공고 중 추출 결과 파일이 있는 것만 가져온다 */
    @Override
    public void run(ApplicationArguments arguments) throws IOException {
        Path root = Path.of(environment.getRequiredProperty("specmatch.import.dir"));
        List<Notice> notices =
                List.of(jsonMapper.readValue(root.resolve("notices.json").toFile(), Notice[].class));
        int imported = 0;
        for (Notice notice : notices) {
            Path parsed = root.resolve("parsed").resolve(notice.noticeId() + ".json");
            if (!Files.exists(parsed)) {
                continue;
            }
            String json = Files.readString(parsed);
            boolean saved = postingImportService.importOne(
                    new ImportedPosting(
                            notice.noticeId(),
                            notice.organizationType(),
                            LocalDate.parse(notice.registeredOn(), DATE),
                            new NoticeDetail(
                                    notice.organization(),
                                    notice.title(),
                                    notice.period(),
                                    notice.pdfUrl(),
                                    notice.regions(),
                                    notice.jobFields()),
                            Files.readString(root.resolve("texts").resolve(notice.noticeId() + ".txt")),
                            json,
                            jsonMapper.readValue(json, ExtractedCriteria.class)),
                    environment.getProperty("specmatch.import.replace", Boolean.class, false));
            imported += saved ? 1 : 0;
        }
        log.info("공고 {}건 중 {}건 가져옴", notices.size(), imported);
    }

    /** notices.json 의 한 줄 */
    record Notice(
            String noticeId,
            String organization,
            String title,
            String registeredOn,
            String organizationType,
            String period,
            String regions,
            String jobFields,
            String headcount,
            String pdfUrl,
            int characters) {}
}
