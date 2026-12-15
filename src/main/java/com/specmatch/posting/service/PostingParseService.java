package com.specmatch.posting.service;

import com.specmatch.posting.client.AlioClient;
import com.specmatch.posting.client.CriteriaExtractClient;
import com.specmatch.posting.client.NoticePdfReader;
import com.specmatch.posting.domain.CertificateEntity;
import com.specmatch.posting.domain.Certificates;
import com.specmatch.posting.domain.ExtractedCriterion;
import com.specmatch.posting.domain.Extraction;
import com.specmatch.posting.domain.ExtractionLogEntity;
import com.specmatch.posting.domain.NoticeDetail;
import com.specmatch.posting.domain.PostingEntity;
import com.specmatch.posting.messaging.PostingParseMessage;
import com.specmatch.posting.repository.CertificateRepository;
import com.specmatch.posting.repository.ExtractionLogRepository;
import com.specmatch.posting.repository.PostingCatalog;
import com.specmatch.posting.repository.PostingRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 공고문 PDF 를 읽어 정량 기준을 추출하고 저장 */
@Service
@RequiredArgsConstructor
public class PostingParseService {

    private final PostingRepository postingRepository;
    private final CertificateRepository certificateRepository;
    private final PostingCatalog postingCatalog;
    private final ExtractionLogRepository extractionLogRepository;
    private final AlioClient alioClient;
    private final NoticePdfReader noticePdfReader;
    private final CriteriaExtractClient criteriaExtractClient;
    private final Clock clock;

    /** 이미 파싱한 공고는 건너뛰어 중복 수신에 멱등 */
    // 외부 호출 동안 DB 연결 하나를 잡고 있다. 워커를 여럿 띄우게 되면 조회와 저장을 트랜잭션 둘로 나눠야 한다.
    @Transactional
    public void parse(PostingParseMessage message) {
        PostingEntity posting = postingRepository.getByNoticeId(message.noticeId());
        if (posting.isParsed()) {
            return;
        }
        NoticeDetail detail = alioClient.fetchDetail(posting.getNoticeId());
        String noticeText = noticePdfReader.read(alioClient.download(detail.pdfUrl()));

        Instant now = clock.instant();
        Extraction extraction = criteriaExtractClient.extract(noticeText);
        extractionLogRepository.save(ExtractionLogEntity.create(posting.getId(), noticeText, extraction, now));
        posting.applyParsed(
                detail,
                extraction.extracted(),
                registerCertificates(extraction.extracted().criteria()),
                now);
        postingCatalog.evict();
    }

    /** 추출한 자격증 이름 중 마스터에 없는 것을 등록 */
    private Certificates registerCertificates(List<ExtractedCriterion> extracted) {
        Set<String> names = extracted.stream()
                .flatMap(criterion -> criterion.names().stream())
                .collect(Collectors.toSet());
        Certificates known = new Certificates(certificateRepository.findAllByNormalizedNameIn(
                names.stream().map(CertificateEntity::normalize).collect(Collectors.toSet())));
        return known.plus(certificateRepository.saveAll(known.missingFrom(names)));
    }
}
