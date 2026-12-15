package com.specmatch.posting.domain;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

/** 자격증 묶음, 이름과 식별자를 서로 찾는다 */
public record Certificates(List<CertificateEntity> all) {

    /** 묶음에 없는 이름으로 새 자격증 생성, 같은 이름은 하나만 */
    public List<CertificateEntity> missingFrom(Collection<String> names) {
        List<String> known =
                all.stream().map(CertificateEntity::getNormalizedName).toList();
        return names.stream()
                .filter(name -> !known.contains(CertificateEntity.normalize(name)))
                .collect(java.util.stream.Collectors.toMap(CertificateEntity::normalize, name -> name, (a, b) -> a))
                .values()
                .stream()
                .map(CertificateEntity::create)
                .toList();
    }

    /** 저장한 자격증을 더한 묶음 */
    public Certificates plus(List<CertificateEntity> saved) {
        return new Certificates(Stream.concat(all.stream(), saved.stream()).toList());
    }

    /** 이름에 해당하는 식별자, 묶음에 반드시 있어야 한다 */
    public Long idOf(String name) {
        String normalized = CertificateEntity.normalize(name);
        return all.stream()
                .filter(certificate -> certificate.getNormalizedName().equals(normalized))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    /** 식별자들의 이름, 묶음에 없는 식별자는 건너뛴다 */
    public List<String> namesOf(Collection<Long> ids) {
        return all.stream()
                .filter(certificate -> ids.contains(certificate.getId()))
                .map(CertificateEntity::getName)
                .toList();
    }
}
