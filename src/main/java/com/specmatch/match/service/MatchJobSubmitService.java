package com.specmatch.match.service;

import com.specmatch.match.domain.ApplicantSpec;
import com.specmatch.match.domain.MatchJobEntity;
import com.specmatch.match.domain.PostingMatch;
import com.specmatch.match.dto.request.MatchRequest;
import com.specmatch.match.dto.response.MatchJobResponse;
import com.specmatch.match.dto.response.MatchResponse;
import com.specmatch.match.messaging.MatchJobMessage;
import com.specmatch.match.messaging.MatchJobPublisher;
import com.specmatch.match.repository.MatchJobRepository;
import com.specmatch.posting.domain.CertificateEntity;
import com.specmatch.posting.domain.Postings;
import com.specmatch.posting.repository.CertificateRepository;
import com.specmatch.posting.repository.PostingRepository;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** 큐를 거치는 매칭, 접수와 계산 */
@Service
@RequiredArgsConstructor
public class MatchJobSubmitService {

    private final MatchJobRepository matchJobRepository;
    private final PostingRepository postingRepository;
    private final CertificateRepository certificateRepository;
    private final MatchJobPublisher matchJobPublisher;
    private final JsonMapper jsonMapper;
    private final Clock clock;

    /** 입력값을 검사하고 작업을 저장한 뒤 큐에 발행, 저장이 커밋된 뒤에 발행한다 */
    public MatchJobResponse submit(MatchRequest request) {
        request.toApplicantSpec();
        MatchJobEntity job =
                matchJobRepository.save(MatchJobEntity.create(UUID.randomUUID().toString(), clock.instant()));
        matchJobPublisher.publish(request.toMessage(job.getId()));
        return MatchJobResponse.from(job);
    }

    /** 메시지의 입력값으로 매칭을 계산해 작업에 결과 저장 */
    @Transactional
    public void complete(MatchJobMessage message) {
        MatchJobEntity job = matchJobRepository.get(message.jobId());
        ApplicantSpec spec = message.toApplicantSpec();
        List<CertificateEntity> certificates = certificateRepository.findAll();
        List<MatchResponse> items = new Postings(postingRepository.findAllPublished())
                .latestPerOrganization().stream()
                        .map(posting -> PostingMatch.of(posting, spec, message.targetOf(posting.getNoticeId())))
                        .map(match -> MatchResponse.of(match, certificates, spec.certificateIds()))
                        .toList();
        job.complete(jsonMapper.writeValueAsString(items), clock.instant());
    }
}
