package com.specmatch.posting.service;

import com.specmatch.posting.domain.CertificateEntity;
import com.specmatch.posting.domain.Certificates;
import com.specmatch.posting.domain.Extraction;
import com.specmatch.posting.domain.ExtractionLogEntity;
import com.specmatch.posting.domain.ImportedPosting;
import com.specmatch.posting.domain.PostingEntity;
import com.specmatch.posting.repository.CertificateRepository;
import com.specmatch.posting.repository.ExtractionLogRepository;
import com.specmatch.posting.repository.PostingCatalog;
import com.specmatch.posting.repository.PostingRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 미리 추출해 둔 공고를 저장, Bedrock 을 부르지 않는다 */
@Service
@RequiredArgsConstructor
public class PostingImportService {

    private static final String MANUAL_MODEL = "claude-code-manual";

    private final PostingRepository postingRepository;
    private final CertificateRepository certificateRepository;
    private final PostingCatalog postingCatalog;
    private final ExtractionLogRepository extractionLogRepository;
    private final Clock clock;

    /** 새 공고를 저장하고 저장했으면 true. 이미 있는 공고는 바꾸기로 했을 때만 지우고 다시 저장한다 */
    @Transactional
    public boolean importOne(ImportedPosting imported, boolean replace) {
        Optional<PostingEntity> existing = postingRepository.findByNoticeId(imported.noticeId());
        if (existing.isPresent() && !replace) {
            return false;
        }
        existing.ifPresent(posting -> {
            postingRepository.delete(posting);
            postingRepository.flush();
        });
        Instant now = clock.instant();
        PostingEntity posting = PostingEntity.create(
                imported.noticeId(),
                imported.detail().organization(),
                imported.detail().title(),
                now);
        posting.describe(imported.organizationType(), imported.registeredOn());
        posting.applyParsed(imported.detail(), imported.extracted(), registerCertificates(imported), now);
        postingRepository.save(posting);
        postingCatalog.evict();
        extractionLogRepository.save(ExtractionLogEntity.create(
                posting.getId(),
                imported.noticeText(),
                new Extraction(imported.extracted(), MANUAL_MODEL, imported.extractedJson(), 0, 0, 0),
                now));
        return true;
    }

    private Certificates registerCertificates(ImportedPosting imported) {
        Set<String> names = imported.extracted().criteria().stream()
                .flatMap(criterion -> criterion.names().stream())
                .collect(Collectors.toSet());
        Certificates known = new Certificates(certificateRepository.findAllByNormalizedNameIn(
                names.stream().map(CertificateEntity::normalize).collect(Collectors.toSet())));
        return known.plus(certificateRepository.saveAll(known.missingFrom(names)));
    }
}
