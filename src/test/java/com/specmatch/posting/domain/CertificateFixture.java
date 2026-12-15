package com.specmatch.posting.domain;

import java.util.List;
import org.springframework.test.util.ReflectionTestUtils;

/** 이름에서 식별자를 정해 주는 자격증 픽스처 */
public final class CertificateFixture {

    private CertificateFixture() {}

    /** 기준들에 나온 자격증 이름으로 식별자가 심긴 묶음 생성 */
    public static Certificates of(List<ExtractedCriterion> criteria) {
        return new Certificates(criteria.stream()
                .flatMap(criterion -> criterion.names().stream())
                .distinct()
                .map(CertificateFixture::withId)
                .toList());
    }

    /** 같은 자격증이면 띄어쓰기가 달라도 같은 식별자 */
    public static Long idOf(String name) {
        return (long) CertificateEntity.normalize(name).hashCode();
    }

    private static CertificateEntity withId(String name) {
        CertificateEntity certificate = CertificateEntity.create(name);
        ReflectionTestUtils.setField(certificate, "id", idOf(name));
        return certificate;
    }
}
