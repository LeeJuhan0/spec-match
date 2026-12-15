package com.specmatch.posting.domain;

import java.util.List;

/** 화면에 내보내는 공고와 자격증 마스터를 한 번에 읽어 둔 묶음 */
public record PublishedCatalog(List<PostingEntity> postings, List<CertificateEntity> certificates) {}
